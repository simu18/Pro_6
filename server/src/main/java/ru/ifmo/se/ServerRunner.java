package ru.ifmo.se;

import com.google.gson.reflect.TypeToken;
import jakarta.validation.ValidationException;
import ru.ifmo.se.controller.Invoker;
import ru.ifmo.se.controller.command.CommandManager;
import ru.ifmo.se.db.dao.CityDao;
import ru.ifmo.se.db.data.DatabaseDump;
import ru.ifmo.se.db.data.DatabaseMetaData;
import ru.ifmo.se.db.exceptions.DatabaseLoadingException;
import ru.ifmo.se.db.exceptions.UniqueIdConstraintViolationException;
import ru.ifmo.se.dto.request.ConnectionRequest;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.ExitRequest;
import ru.ifmo.se.dto.response.GeneralResponse;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.model.City;
import ru.ifmo.se.service.dto.ClientState;
import ru.ifmo.se.service.dto.SaveRequest;
import ru.ifmo.se.service.io.exceptions.FileReadPermissionException;
import ru.ifmo.se.service.io.reader.Mode;
import ru.ifmo.se.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.service.json.exceptions.JsonReadingException;
import ru.ifmo.se.service.json.reader.JsonReader;
import ru.ifmo.se.service.receiver.ModificationReceiver;
import ru.ifmo.se.service.receiver.ViewReceiver;
import ru.ifmo.se.service.validation.ValidationService;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Set;

public class ServerRunner {
    private final int port;
    private final File dbFile;
    private final BufferedDataWriter infoWriter;
    private Selector selector;
    private ServerSocketChannel serverSocketChannel;
    private Invoker invoker;
    private JsonReader<DatabaseDump<City>> jsonReader;
    private ValidationService validationService;

    public ServerRunner(int port, File dbFile) {
        this.port = port;
        this.dbFile = dbFile;
        this.jsonReader = new JsonReader<>(new TypeToken<DatabaseDump<City>>() {
        }.getType());
        this.validationService = new ValidationService();
        this.infoWriter = new BufferedDataWriter( Mode.CONSOLE);
    }

    public void start() {
        try {
            initAll();

            selector = Selector.open();
            serverSocketChannel = ServerSocketChannel.open();
            serverSocketChannel.bind(new InetSocketAddress(port));
            serverSocketChannel.configureBlocking(false);
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

            infoWriter.writeInfo("Server started on port " + port);

            runProcess();
        } catch (IOException e) {
            infoWriter.writeErrorMessage("An error occurred during server startup: " + e.getMessage());
        } catch (JsonReadingException | DatabaseLoadingException |
                 FileReadPermissionException | ValidationException e) {
            infoWriter.writeErrorMessage(e.getMessage());
        }
    }

    private void runProcess() throws IOException {
        // Запуск отдельного потока-демона для обработки команд с консоли
        Thread consoleThread = new Thread(() -> {
            try (BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in))) {
                while (!Thread.currentThread().isInterrupted()) {
                    if (consoleReader.ready()) {
                        String commandLine = consoleReader.readLine();
                        if (commandLine != null && !commandLine.trim().isEmpty()) {
                            handleConsoleCommand(commandLine.trim().toLowerCase());
                        }
                    }
                    Thread.sleep(100); // Небольшая задержка, чтобы не нагружать процессор
                }
            } catch (IOException | InterruptedException e) {
                // Игнорируем, так как это ожидаемое прерывание
            }
        });
        consoleThread.setDaemon(true);
        consoleThread.start();

        while (serverSocketChannel.isOpen()) {
            selector.select();
            Set<SelectionKey> selectedKeys = selector.selectedKeys();
            Iterator<SelectionKey> keyIterator = selectedKeys.iterator();

            while (keyIterator.hasNext()) {
                SelectionKey key = keyIterator.next();
                keyIterator.remove();

                if (!key.isValid()) {
                    continue;
                }

                if (key.isAcceptable()) {
                    handleAccept(key);
                } else if (key.isReadable()) {
                    handleRead(key);
                }
            }
        }
    }

    private void handleAccept(SelectionKey key) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel clientChannel = serverChannel.accept();
        clientChannel.configureBlocking(false);
        clientChannel.register(selector, SelectionKey.OP_READ, new ClientState(clientChannel));
        infoWriter.writeInfo("Accepted new connection from " + clientChannel.getRemoteAddress());
    }

    private void handleRead(SelectionKey key) {
        ClientState clientState = (ClientState) key.attachment();
        SocketChannel clientChannel = clientState.getChannel();
        ByteBuffer buffer = clientState.getReadBuffer();

        try {
            int bytesRead = clientChannel.read(buffer);

            if (bytesRead == -1) {
                clientChannel.close();
                key.cancel();
                infoWriter.writeInfo("Client disconnected: " + clientChannel.getRemoteAddress());
                return;
            }

            if (bytesRead > 0) {
                buffer.flip();
                if (!clientState.isInitialized()) {
                    handleHandshake(clientState);
                } else {
                    handleCommandRequest(clientState);
                }
            }
        } catch (IOException | ClassNotFoundException e) {
//            infoWriter.writeErrorMessage("Error handling client request: " + e.getMessage());
            try {
                clientChannel.close();
            } catch (IOException ex) {
                infoWriter.writeErrorMessage("Error closing channel: " + ex.getMessage());
            }
        }
    }

    private void handleHandshake(ClientState clientState) throws IOException, ClassNotFoundException {
        Object receivedObject = receiveObject(clientState.getReadBuffer());
        if (receivedObject instanceof ConnectionRequest) {
            infoWriter.writeInfo("Received handshake from " + clientState.getChannel().getRemoteAddress());
            GeneralResponse successResponse = ResponseBuilder.createSuccessResponse("Connection established successfully!");
            sendResponse(clientState.getChannel(), successResponse);
            clientState.setInitialized(true);
        } else {
            throw new IOException("Unexpected initial request type. Expected ConnectionRequest.");
        }
        clientState.getReadBuffer().clear();
    }

    private void handleCommandRequest(ClientState clientState) throws IOException, ClassNotFoundException {
        try {
            Request request = (Request) receiveObject(clientState.getReadBuffer());
            infoWriter.writeInfo("Received command '" + request.getClass() + "' from " + clientState.getChannel().getRemoteAddress());

            Response response = invoker.execute(request);

            sendResponse(clientState.getChannel(), response);
        } catch (StreamCorruptedException e) {
            infoWriter.writeDebugMessage("Partial object read. Waiting for more data.");
        } finally {
            clientState.getReadBuffer().clear();
        }
    }

    private void sendResponse(SocketChannel clientChannel, Response response) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(response);
        oos.flush();
        ByteBuffer responseBuffer = ByteBuffer.wrap(baos.toByteArray());
        clientChannel.write(responseBuffer);
    }

    private Object receiveObject(ByteBuffer buffer) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(buffer.array(), 0, buffer.limit());
             ObjectInputStream ois = new ObjectInputStream(bais)) {
            return ois.readObject();
        }
    }

    private void handleConsoleCommand(String command) {
        if ("save".equals(command)) {
            try {
                invoker.execute(new SaveRequest());
                infoWriter.writeInfo("Command 'save' executed successfully.");
            } catch (Exception e) {
                infoWriter.writeErrorMessage("Error executing 'save' command: " + e.getMessage());
            }
        } else if ("exit".equals(command)) {
            try {
                invoker.execute(new ExitRequest());
                infoWriter.writeInfo("Command 'exit' executed. Shutting down.");
            } catch (Exception e) {
                infoWriter.writeErrorMessage("Error executing 'exit' command: " + e.getMessage());
            } finally {
                System.exit(0);
            }
        } else {
            infoWriter.writeErrorMessage("Unknown command: " + command + ". Use 'save' or 'exit'.");
        }
    }

    private DatabaseDump<City> loadDatabaseFromFile(File dbFile) throws JsonReadingException, DatabaseLoadingException, FileReadPermissionException, ValidationException {
        if (!dbFile.exists()) {
            try {
                boolean createdNewFile = dbFile.createNewFile();
                if (createdNewFile) {
                    infoWriter.writeInfo(
                            "Database file at path %s does not exist. A new file has been created. \nYou can continue working!"
                                    .formatted(dbFile.getAbsoluteFile()));
                } else {
                    throw new DatabaseLoadingException(
                            "Database file at path %s does not exist. Please specify a correct path.".formatted(
                                    dbFile.getAbsoluteFile()));
                }
                return createDatabaseDump();
            } catch (IOException e) {
                throw new DatabaseLoadingException(
                        "Error occurred while creating new file at path %s".formatted(dbFile.getAbsoluteFile()), e);
            }
        } else {
            if (!dbFile.canRead()) {
                throw new FileReadPermissionException("Unable to read the data file. Please grant read permission.");
            }
            DatabaseDump<City> dump = jsonReader.readFromFile(dbFile);
            if (dump == null) {
                dump = createDatabaseDump();
            }
            if (validationService.hasDuplicatesId(dump.getList())) {
                throw new UniqueIdConstraintViolationException(
                        "The data contains duplicate IDs. Please provide valid data.");
            }
            validationService.validateConstraints(dump.getList());
            return dump;
        }
    }

    /**
     * Creates a new empty database dump.
     */
    private DatabaseDump<City> createDatabaseDump() {
        DatabaseMetaData metaData = DatabaseMetaData.builder()
                .clazz(LinkedList.class)
                .localDateTime(LocalDateTime.now())
                .size(0L)
                .build();
        return new DatabaseDump<>(metaData, new LinkedList<>());
    }

    /**
     * Initializes all components.
     */
    private void initAll() throws JsonReadingException, DatabaseLoadingException, FileReadPermissionException, ValidationException {
        this.jsonReader = new JsonReader<>(new TypeToken<DatabaseDump<City>>() {
        }.getType());
        this.validationService = new ValidationService();
        DatabaseDump<City> dump = loadDatabaseFromFile(dbFile);
        CityDao cityDao = new CityDao(dump);
        ModificationReceiver modificationReceiver = new ModificationReceiver(cityDao);
        ViewReceiver viewReceiver = new ViewReceiver(cityDao);
        CommandManager commandManager =
                new CommandManager(modificationReceiver, viewReceiver, infoWriter, dbFile);
        invoker = new Invoker(commandManager);
    }
}