package ru.ifmo.se.controller.command.modification;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.UpdateRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.model.City;
import ru.ifmo.se.service.receiver.ModificationReceiver;

/**
 * The UpdateCommand updates an element in the collection by its ID.
 * It is adapted for the client-server architecture, where the ID and the new City object
 * are received as part of the request object.
 */
public class UpdateCommand extends AbstractCommand {
    private final ModificationReceiver modificationReceiver;

    /**
     * Constructs an UpdateCommand with the modification receiver.
     *
     * @param modificationReceiver The receiver that handles collection modification operations.
     */
    public UpdateCommand(ModificationReceiver modificationReceiver) {
        super(CommandName.UPDATE, CommandDescription.UPDATE);
        this.modificationReceiver = modificationReceiver;
    }

    /**
     * Executes the update command. It updates an element in the collection
     * that corresponds to the ID provided in the request with a new City object.
     *
     * @param request The UpdateRequest containing the ID and the new City object.
     * @return A Response indicating the outcome of the operation.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof UpdateRequest updateRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for the '" + getName() + "' command.");
        }

        long id = updateRequest.getId();
        City updatedCity = updateRequest.getCity();

        boolean updated = modificationReceiver.update(id, updatedCity);

        if (updated) {
            return ResponseBuilder.createSuccessResponse(String.format("Element with id %d successfully updated.", id));
        } else {
            return ResponseBuilder.createSuccessResponse(String.format("Element with id %d does not exist in the collection.", id));
        }
    }
}