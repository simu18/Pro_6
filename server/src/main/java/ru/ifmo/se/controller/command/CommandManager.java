package ru.ifmo.se.controller.command;

import ru.ifmo.se.controller.command.modification.*;
import ru.ifmo.se.controller.command.view.*;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.*;
import ru.ifmo.se.dto.request.view.*;
import ru.ifmo.se.service.dto.SaveRequest;
import ru.ifmo.se.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.service.receiver.ModificationReceiver;
import ru.ifmo.se.service.receiver.ViewReceiver;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The CommandManager class is responsible for managing and executing commands in the application.
 * It stores all available commands and handles their initialization and retrieval based on the request type.
 *
 * <p>This version is adapted for a client-server architecture, where the server only processes
 * business logic and does not handle user input/output.</p>
 */
public class CommandManager {
    private final Map<Class<? extends Request>, AbstractCommand> allCommands = new HashMap<>();
    private final ModificationReceiver modificationReceiver;
    private final ViewReceiver viewReceiver;
    private final BufferedDataWriter infoWriter;
    private final File dbFilePath;

    /**
     * Constructs a CommandManager with the given receivers for command execution.
     *
     * @param modificationReceiver The receiver for modification commands.
     * @param viewReceiver The receiver for view commands.
     * @param infoWriter The writer for server-side console output.
     * @param dbFilePath The path to the database file.
     */
    public CommandManager(ModificationReceiver modificationReceiver, ViewReceiver viewReceiver, BufferedDataWriter infoWriter, File dbFilePath) {
        this.modificationReceiver = modificationReceiver;
        this.viewReceiver = viewReceiver;
        this.infoWriter = infoWriter;
        this.dbFilePath = dbFilePath;
        initializeAllCommands();
    }

    /**
     * Retrieves a command instance based on its corresponding request type.
     *
     * @param requestType The Class object of the Request.
     * @return The AbstractCommand associated with the request type, or null if not found.
     */
    public AbstractCommand getCommand(Class<? extends Request> requestType) {
        return allCommands.get(requestType);
    }

    /**
     * Initializes all available commands.
     */
    private void initializeAllCommands() {
        // Карта для команд, доступных клиенту
        Map<Class<? extends Request>, AbstractCommand> clientCommands = new HashMap<>();

        // Инициализация команд модификации
        clientCommands.put(AddRequest.class, new AddCommand(modificationReceiver));
        clientCommands.put(ClearRequest.class, new ClearCommand(modificationReceiver));
        clientCommands.put(RemoveByIdRequest.class, new RemoveByIdCommand(modificationReceiver));
        clientCommands.put(RemoveHeadRequest.class, new RemoveHead(modificationReceiver));
        clientCommands.put(RemoveAllByPopulationDensityRequest.class, new RemoveAllByPopulationDensityCommand(modificationReceiver));
        clientCommands.put(UpdateRequest.class, new UpdateCommand(modificationReceiver));
        clientCommands.put(AddIfMaxRequest.class, new AddIfMaxCommand(modificationReceiver));

        // Инициализация команд просмотра
        clientCommands.put(InfoRequest.class, new InfoCommand(viewReceiver));
        clientCommands.put(PrintFieldDescendingGovernmentRequest.class, new PrintFieldDescendingGovernment(viewReceiver));
        clientCommands.put(ShowRequest.class, new ShowCommand(viewReceiver));
        clientCommands.put(HeadRequest.class, new HeadCommand(viewReceiver));
        clientCommands.put(FilterLessThanPopulationDensityRequest.class, new FilterLessThanPopulationDensityCommand(viewReceiver));

        // Инициализация команды Help, которая будет содержать только клиентские команды
        clientCommands.put(HelpRequest.class, new HelpCommand(clientCommands.values().stream()
                .collect(Collectors.toMap(AbstractCommand::getName, command -> command))));

        // Добавляем все клиентские команды в основную карту
        allCommands.putAll(clientCommands);

        // Инициализация и добавление серверных команд (недоступных клиенту) в основную карту
        allCommands.put(SaveRequest.class, new SaveCommand(modificationReceiver, dbFilePath, infoWriter));
        allCommands.put(ExitRequest.class, new ExitCommand(modificationReceiver, infoWriter));
    }
}