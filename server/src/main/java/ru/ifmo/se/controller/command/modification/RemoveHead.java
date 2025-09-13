package ru.ifmo.se.controller.command.modification;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.RemoveHeadRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.service.receiver.ModificationReceiver;

/**
 * The RemoveHead class removes the first element from the collection.
 * This command is designed for a client-server architecture, where the
 * server performs the removal and returns the result.
 */
public class RemoveHead extends AbstractCommand {
    private final ModificationReceiver modificationReceiver;

    /**
     * Constructs a RemoveHead command with the modification receiver.
     *
     * @param modificationReceiver The receiver that handles collection modification operations.
     */
    public RemoveHead(ModificationReceiver modificationReceiver) {
        super(CommandName.REMOVE_HEAD, CommandDescription.REMOVE_HEAD);
        this.modificationReceiver = modificationReceiver;
    }

    /**
     * Executes the remove_head command. It removes the first element from the collection.
     *
     * @param request The RemoveHeadRequest object.
     * @return A Response indicating the outcome of the operation.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof RemoveHeadRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for the '" + getName() + "' command.");
        }

        boolean removed = modificationReceiver.removeFirst();

        if (removed) {
            return ResponseBuilder.createSuccessResponse("The first element was successfully removed.");
        } else {
            return ResponseBuilder.createSuccessResponse("The collection is empty. No element was removed.");
        }
    }
}