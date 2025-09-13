package ru.ifmo.se.controller.command.modification;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.RemoveByIdRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.service.receiver.ModificationReceiver;

/**
 * The RemoveByIdCommand removes an element from the collection by its ID.
 * It is adapted for the client-server architecture, where the ID is received
 * as part of the request object.
 */
public class RemoveByIdCommand extends AbstractCommand {
    private final ModificationReceiver modificationReceiver;

    /**
     * Constructs a RemoveByIdCommand with the modification receiver.
     *
     * @param modificationReceiver The receiver that handles collection modification operations.
     */
    public RemoveByIdCommand(ModificationReceiver modificationReceiver) {
        super(CommandName.REMOVE_BY_ID, CommandDescription.REMOVE_BY_ID);
        this.modificationReceiver = modificationReceiver;
    }

    /**
     * Executes the remove_by_id command. It removes the element from the collection
     * that corresponds to the ID provided in the request.
     *
     * @param request The RemoveByIdRequest containing the ID of the element to remove.
     * @return A Response indicating the outcome of the operation.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof RemoveByIdRequest removeByIdRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for the '" + getName() + "' command.");
        }

        long id = removeByIdRequest.getId();
        boolean removed = modificationReceiver.removeById(id);

        if (removed) {
            return ResponseBuilder.createSuccessResponse(String.format("Element with id: %d successfully removed.", id));
        } else {
            return ResponseBuilder.createSuccessResponse(String.format("Element with id: %d does not exist in the collection.", id));
        }
    }
}