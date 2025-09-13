package ru.ifmo.se.controller.command.modification;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.RemoveAllByPopulationDensityRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.service.receiver.ModificationReceiver;

/**
 * The RemoveAllByPopulationDensityCommand removes all elements from the collection
 * whose population density matches the specified value.
 * This command is designed for a client-server architecture, where the client
 * provides the population density value in the request.
 */
public class RemoveAllByPopulationDensityCommand extends AbstractCommand {
    private final ModificationReceiver modificationReceiver;

    /**
     * Constructs a RemoveAllByPopulationDensityCommand with the modification receiver.
     *
     * @param modificationReceiver The receiver that handles collection modification operations.
     */
    public RemoveAllByPopulationDensityCommand(ModificationReceiver modificationReceiver) {
        super(CommandName.REMOVE_ALL_BY_POPULATION_DENSITY, CommandDescription.REMOVE_ALL_BY_POPULATION_DENSITY);
        this.modificationReceiver = modificationReceiver;
    }

    /**
     * Executes the remove_all_by_population_density command. It removes elements from the collection
     * based on the population density value from the request.
     *
     * @param request The RemoveAllByPopulationDensityRequest containing the population density value.
     * @return A Response indicating the outcome of the operation.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof RemoveAllByPopulationDensityRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for '" + getName() + "' command.");
        }

        RemoveAllByPopulationDensityRequest removeRequest = (RemoveAllByPopulationDensityRequest) request;
        long populationDensity = removeRequest.getPopulationDensity();
        long countRemoved = modificationReceiver.removeAllByPopulationDensity(populationDensity);

        return ResponseBuilder.createSuccessResponse(
                "Number of elements removed with populationDensity = " + populationDensity + ": " + countRemoved);
    }
}