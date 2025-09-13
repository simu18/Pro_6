package ru.ifmo.se.client.controller.command.modification;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.RemoveAllByPopulationDensityRequest;
import ru.ifmo.se.dto.response.Response;

public class RemoveAllByPopulationDensityCommand extends AbstractCommand {

    public RemoveAllByPopulationDensityCommand(BufferedDataWriter infoWriter) {
        super(CommandName.REMOVE_ALL_BY_POPULATION_DENSITY, CommandDescription.REMOVE_ALL_BY_POPULATION_DENSITY, true,
                infoWriter);
    }

    @Override
    protected Request createRequest(String arg) {
        try {
            long populationDensity = Long.parseLong(arg);
            return new RemoveAllByPopulationDensityRequest(populationDensity);
        } catch (NumberFormatException e) {
            infoWriter.writeErrorMessage("Invalid argument format. Please provide a numeric value for populationDensity.");
            return null;
        }
    }
}