package ru.ifmo.se.client.controller.command.modification;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.service.io.utils.CityReader;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.UpdateRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.model.City;

public class UpdateCommand extends AbstractCommand {
    private final CityReader cityReader;

    public UpdateCommand(CityReader cityReader, BufferedDataWriter infoWriter) {
        super(CommandName.UPDATE, CommandDescription.UPDATE, true, infoWriter);
        this.cityReader = cityReader;
    }

    @Override
    protected Request createRequest(String arg) {
        try {
            long id = Long.parseLong(arg);
            infoWriter.writeInfo("Enter the new city data:");
            City city = cityReader.readCity();
            return new UpdateRequest(id, city);
        } catch (NumberFormatException e) {
            infoWriter.writeErrorMessage("Error parsing the ID. Make sure the ID is an integer.");
            return null;
        }
    }
}