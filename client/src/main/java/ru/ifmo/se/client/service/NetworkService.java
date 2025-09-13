package ru.ifmo.se.client.service;

import ru.ifmo.se.dto.request.ConnectionRequest;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

/**
 * The NetworkService class is responsible for handling all network communication with the server.
 * It manages a single, persistent connection throughout its lifecycle.
 */
public class NetworkService {
    private final String serverAddress;
    private final int serverPort;
    private SocketChannel clientChannel;

    /**
     * Constructs a NetworkService and establishes a persistent connection to the server.
     *
     * @param serverAddress The server's IP address or hostname.
     * @param serverPort    The server's port number.
     * @throws IOException if an I/O error occurs during connection setup.
     */
    public NetworkService(String serverAddress, int serverPort) throws IOException {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
        establishConnection();
    }

    private void establishConnection() throws IOException {
        try {
            clientChannel = SocketChannel.open();
            clientChannel.configureBlocking(true); // Клиент работает в блокирующем режиме для простоты
            clientChannel.connect(new InetSocketAddress(serverAddress, serverPort));

            // Отправляем ConnectionRequest
            sendObject(new ConnectionRequest());

            // Ждём ответа от сервера
            Response response = (Response) receiveObject();
            if (!response.isSuccess()) {
                throw new IOException("Failed to establish connection: " + response.getMessage());
            }

        } catch (ClassNotFoundException e) {
            throw new IOException("Failed to establish connection due to a serialization issue.", e);
        }
    }

    /**
     * Sends a Request object to the server using the persistent connection and returns the corresponding Response.
     *
     * @param request The Request object to be sent.
     * @return The Response object received from the server.
     * @throws IOException            if an I/O error occurs during communication.
     * @throws ClassNotFoundException if the class of a serialized object cannot be found.
     */
    public Response sendRequest(Request request) throws IOException, ClassNotFoundException {
        sendObject(request);
        return (Response) receiveObject();
    }

    /**
     * Closes the persistent connection and all associated streams.
     *
     * @throws IOException if an I/O error occurs.
     */
    public void closeConnection() throws IOException {
        if (clientChannel != null && clientChannel.isOpen()) {
            clientChannel.close();
        }
    }

    /**
     * Serializes and sends an object through the SocketChannel.
     */
    private void sendObject(Object object) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(object);
        oos.flush();
        ByteBuffer buffer = ByteBuffer.wrap(baos.toByteArray());
        clientChannel.write(buffer);
    }

    /**
     * Receives and deserializes an object from the SocketChannel.
     */
    private Object receiveObject() throws IOException, ClassNotFoundException {
        ByteBuffer buffer = ByteBuffer.allocate(4096);
        clientChannel.read(buffer);
        buffer.flip();
        ByteArrayInputStream bais = new ByteArrayInputStream(buffer.array(), 0, buffer.limit());
        ObjectInputStream ois = new ObjectInputStream(bais);
        return ois.readObject();
    }
}