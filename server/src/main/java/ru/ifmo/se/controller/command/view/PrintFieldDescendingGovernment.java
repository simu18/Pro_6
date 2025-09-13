package ru.ifmo.se.controller.command.view;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.PrintFieldDescendingGovernmentRequest;
import ru.ifmo.se.dto.response.PrintGovernmentResponse;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.model.Government;
import ru.ifmo.se.service.receiver.ViewReceiver;

import java.util.List;

/**
 * The PrintFieldDescendingGovernment command retrieves and returns a list of all
 * government field values from the collection in descending order.
 * This command is adapted for a client-server architecture.
 */
public class PrintFieldDescendingGovernment extends AbstractCommand {
    private final ViewReceiver viewReceiver;

    /**
     * Constructs a PrintFieldDescendingGovernment command with the view receiver.
     *
     * @param viewReceiver The receiver that handles view operations.
     */
    public PrintFieldDescendingGovernment(ViewReceiver viewReceiver) {
        super(CommandName.PRINT_FIELD_DESCENDING_GOVERNMENT, CommandDescription.PRINT_FIELD_DESCENDING_GOVERNMENT);
        this.viewReceiver = viewReceiver;
    }

    /**
     * Executes the print_field_descending_government command. It retrieves and returns
     * all government field values from the collection in descending order.
     *
     * @param request The PrintFieldDescendingGovernmentRequest object.
     * @return A Response containing the sorted government values or a message if none are found.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof PrintFieldDescendingGovernmentRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for the '" + getName() + "' command.");
        }

        List<Government> governments = viewReceiver.getGovernmentsDescending();

        if (governments.isEmpty()) {
            return ResponseBuilder.createSuccessResponse("No government values found in the collection.");
        } else {
            return new PrintGovernmentResponse(governments);
        }
    }
}