package ru.ifmo.se.controller.command.view;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.HeadRequest;
import ru.ifmo.se.dto.response.HeadResponse;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.model.City;
import ru.ifmo.se.service.receiver.ViewReceiver;

import java.util.Optional;

/**
 * The HeadCommand returns the first element of the collection.
 * This command is adapted for a client-server architecture.
 */
public class HeadCommand extends AbstractCommand {
    private final ViewReceiver viewReceiver;

    /**
     * Constructs a HeadCommand with the view receiver.
     *
     * @param viewReceiver The receiver that handles view operations.
     */
    public HeadCommand(ViewReceiver viewReceiver) {
        super(CommandName.HEAD, CommandDescription.HEAD);
        this.viewReceiver = viewReceiver;
    }

    /**
     * Executes the head command. It finds and returns the first element of the collection.
     *
     * @param request The HeadRequest object.
     * @return A Response containing the first element or a message if the collection is empty.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof HeadRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for the '" + getName() + "' command.");
        }

        Optional<City> firstCity = viewReceiver.findFirst();

        if (firstCity.isPresent()) {
            return new HeadResponse(firstCity.get());
        } else {
            return ResponseBuilder.createSuccessResponse("The collection is empty.");
        }
    }
}