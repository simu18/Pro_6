package ru.ifmo.se.controller.command.modification;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.ClearRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.service.receiver.ModificationReceiver;

/**
 * The ClearCommand class clears the entire collection.
 * This command is designed for a client-server architecture.
 */
public class ClearCommand extends AbstractCommand {
    private final ModificationReceiver modificationReceiver;

    /**
     * Constructs a ClearCommand with the modification receiver.
     *
     * @param modificationReceiver The receiver that handles collection modification operations.
     */
    public ClearCommand(ModificationReceiver modificationReceiver) {
        super(CommandName.CLEAR, CommandDescription.CLEAR);
        this.modificationReceiver = modificationReceiver;
    }

    /**
     * Executes the clear command by clearing the collection.
     *
     * @param request The ClearRequest object.
     * @return A Response indicating the outcome of the operation.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof ClearRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for the '" + getName() + "' command.");
        }

        modificationReceiver.clear();
        return ResponseBuilder.createSuccessResponse("Collection successfully cleared.");
    }
}