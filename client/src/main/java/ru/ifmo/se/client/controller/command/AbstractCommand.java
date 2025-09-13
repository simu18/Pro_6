package ru.ifmo.se.client.controller.command;

import lombok.Data;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.response.Response;

/**
 * Abstract base class for client commands.
 * Each command has a name, description, and may require an argument.
 * <p>Subclasses must implement methods to prepare a request and handle a response.</p>
 */
@Data
public abstract class AbstractCommand {
    private final String name;
    private final String description;
    private final boolean requiresArgument;
    private final boolean isLocalCommand; // Новый флаг для локальных команд
    protected final BufferedDataWriter infoWriter;

    // Конструктор для сетевых команд
    public AbstractCommand(String name, String description, boolean requiresArgument, BufferedDataWriter infoWriter) {
        this(name, description, requiresArgument, false, infoWriter);
    }

    // Основной конструктор с флагом локальности
    public AbstractCommand(String name, String description, boolean requiresArgument, boolean isLocalCommand, BufferedDataWriter infoWriter) {
        this.name = name;
        this.description = description;
        this.requiresArgument = requiresArgument;
        this.isLocalCommand = isLocalCommand;
        this.infoWriter = infoWriter;
    }

    /**
     * Prepares the Request object to be sent to the server.
     * This method handles argument validation.
     *
     * @param arg the command's arguments from the user
     * @return the prepared Request object or null if validation fails
     */
    public final Request prepareRequest(String arg) {
        if (requiresArgument && (arg == null || arg.trim().isEmpty())) {
            infoWriter.writeErrorMessage("This command requires a parameter.");
            return null;
        }
        return createRequest(arg);
    }

    /**
     * Defines the specific logic for creating a Request.
     *
     * @param arg the argument for the command
     * @return the created Request object
     */
    protected abstract Request createRequest(String arg);

    /**
     * Executes the command locally.
     * This method is intended only for local commands.
     *
     * @param arg the command's arguments from the user
     */
    public void executeLocally(String arg) {
        // Дефолтная реализация для локальных команд
        throw new UnsupportedOperationException("This is a local command but `executeLocally` is not implemented.");
    }

    /**
     * Handles the Response object received from the server.
     *
     * @param response the Response object from the server
     */
    public void handleResponse(Response response) {
        if (response.isSuccess()) {
            infoWriter.writeInfo(response.getMessage());
        } else {
            infoWriter.writeErrorMessage(response.getMessage());
        }
    }
}