package ru.ifmo.se.client.controller.command.modification;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.utils.CityReader;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.AddIfMaxRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.model.City;

public class AddIfMaxCommand extends AbstractCommand {
    private final CityReader cityReader;

    public AddIfMaxCommand(CityReader cityReader, BufferedDataWriter infoWriter) {
        super(CommandName.ADD_IF_MAX, CommandDescription.ADD_IF_MAX, false, infoWriter);
        this.cityReader = cityReader;
    }

    @Override
    protected Request createRequest(String arg) {
        City newCity = cityReader.readCity();
        return new AddIfMaxRequest(newCity);
    }

}