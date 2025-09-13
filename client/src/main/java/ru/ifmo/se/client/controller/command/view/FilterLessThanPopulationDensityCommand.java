package ru.ifmo.se.client.controller.command.view;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.utils.CityOutputHelper;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.FilterLessThanPopulationDensityRequest;
import ru.ifmo.se.dto.response.FilterResponse;
import ru.ifmo.se.dto.response.GeneralResponse;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.model.City;

import java.util.Collection;

public class FilterLessThanPopulationDensityCommand extends AbstractCommand {
    private final CityOutputHelper outputHelper;

    public FilterLessThanPopulationDensityCommand(BufferedDataWriter infoWriter, CityOutputHelper outputHelper) {
        super(CommandName.FILTER_LESS_THAN_POPULATION_DENSITY, CommandDescription.FILTER_LESS_THAN_POPULATION_DENSITY, true, infoWriter);
        this.outputHelper = outputHelper;
    }

    @Override
    protected Request createRequest(String arg) {
        try {
            long populationDensity = Long.parseLong(arg);
            return new FilterLessThanPopulationDensityRequest(populationDensity);
        } catch (NumberFormatException e) {
            infoWriter.writeErrorMessage("Invalid argument format. Please provide a numeric value for populationDensity.");
            return null;
        }
    }

    @Override
    public void handleResponse(Response response) {
        if (response instanceof FilterResponse filterResponse && filterResponse.isSuccess()) {
//            FilterResponse filterResponse = (FilterResponse) response;
            Collection<City> filteredCities = filterResponse.getCities();

            if (filteredCities.isEmpty()) {
                infoWriter.writeInfo("No cities found with the specified population density.");
            } else {
                infoWriter.writeInfo("Cities with population density less than the specified value:");
                outputHelper.showCollectionCity(filteredCities);
            }
        } else if (response instanceof GeneralResponse generalResponse){
            infoWriter.writeErrorMessage(generalResponse.getMessage());
        }
        else {
            infoWriter.writeErrorMessage(response.getMessage());
        }
    }
}