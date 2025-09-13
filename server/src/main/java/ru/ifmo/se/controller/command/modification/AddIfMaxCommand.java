package ru.ifmo.se.controller.command.modification;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.AddIfMaxRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.model.City;
import ru.ifmo.se.service.receiver.ModificationReceiver;

/**
 * The AddIfMaxCommand class adds a new City element to the collection if its value is greater
 * than the maximum element in the collection. This command is designed for a client-server architecture,
 * where the client provides the City object, and the server performs the validation and addition.
 */
public class AddIfMaxCommand extends AbstractCommand {
    private final ModificationReceiver modificationReceiver;

    /**
     * Constructs an AddIfMaxCommand with the modification receiver.
     *
     * @param modificationReceiver The receiver that handles collection modification operations.
     */
    public AddIfMaxCommand(ModificationReceiver modificationReceiver) {
        super(CommandName.ADD_IF_MAX, CommandDescription.ADD_IF_MAX);
        this.modificationReceiver = modificationReceiver;
    }

    /**
     * Executes the add_if_max command. It checks if the provided city is the maximum
     * and adds it to the collection if true.
     *
     * @param request The AddIfMaxRequest containing the City object to be evaluated.
     * @return A Response indicating the outcome of the operation.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof AddIfMaxRequest addIfMaxRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for add_if_max command.");
        }

        City newCity = addIfMaxRequest.getCity();

        if (modificationReceiver.isMax(newCity)) {
            modificationReceiver.add(newCity);
            return ResponseBuilder.createSuccessResponse("Element  succesfully added.");
        } else {
            return ResponseBuilder.createSuccessResponse(
                    "The element has not been added. It is no more than the maximum item in the collection.");
        }
    }
}