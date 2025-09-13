package ru.ifmo.se.controller.command.modification;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.AddRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.service.receiver.ModificationReceiver;

/**
 * The AddCommand class adds a new City element to the collection.
 * It is designed for a client-server architecture, taking a pre-built City object
 * from the request instead of interacting with the user for input.
 */
public class AddCommand extends AbstractCommand {
    private final ModificationReceiver modificationReceiver;

    /**
     * Constructs an AddCommand with the modification receiver.
     *
     * @param modificationReceiver The receiver that handles collection modification operations.
     */
    public AddCommand(ModificationReceiver modificationReceiver) {
        super(CommandName.ADD, CommandDescription.ADD);
        this.modificationReceiver = modificationReceiver;
    }

    /**
     * Executes the add command by adding the city from the request to the collection.
     *
     * @param request The AddRequest containing the City object to be added.
     * @return A Response indicating the outcome of the operation.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof AddRequest addRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for add command.");
        }

        modificationReceiver.add(addRequest.getCity());
        return ResponseBuilder.createSuccessResponse("Element succesfully added.");
    }
}