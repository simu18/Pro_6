package ru.ifmo.se.controller.command.view;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.FilterLessThanPopulationDensityRequest;
import ru.ifmo.se.dto.response.FilterResponse;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.model.City;
import ru.ifmo.se.service.receiver.ViewReceiver;

import java.util.List;
import java.util.stream.Collectors;

/**
 * The FilterLessThanPopulationDensityCommand filters and returns all elements
 * from the collection whose population density is less than the specified value.
 * This command is adapted for a client-server architecture.
 */
public class FilterLessThanPopulationDensityCommand extends AbstractCommand {
    private final ViewReceiver viewReceiver;

    /**
     * Constructs a FilterLessThanPopulationDensityCommand with the view receiver.
     *
     * @param viewReceiver The receiver that handles view operations.
     */
    public FilterLessThanPopulationDensityCommand(ViewReceiver viewReceiver) {
        super(CommandName.FILTER_LESS_THAN_POPULATION_DENSITY, CommandDescription.FILTER_LESS_THAN_POPULATION_DENSITY);
        this.viewReceiver = viewReceiver;
    }

    /**
     * Executes the filter_less_than_population_density command. It filters the collection
     * and returns the matching elements in the response.
     *
     * @param request The FilterLessThanPopulationDensityRequest containing the population density value.
     * @return A Response containing the filtered cities.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof FilterLessThanPopulationDensityRequest filterRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for the '" + getName() + "' command.");
        }

        long populationDensity = filterRequest.getPopulationDensity();
        List<City> filteredCities = viewReceiver.filterLessThanPopulationDensity(populationDensity)
                .stream().collect(Collectors.toList());

        if (filteredCities.isEmpty()) {
            return ResponseBuilder.createSuccessResponse(
                    "No cities found with populationDensity less than " + populationDensity + ".");
        } else {
            return new FilterResponse(filteredCities);
        }
    }
}