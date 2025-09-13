package ru.ifmo.se.client.controller.command.modification;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.utils.CityReader;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.AddRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.model.City;

public class AddCommand extends AbstractCommand {
    private final CityReader cityReader;

    public AddCommand(CityReader cityReader, BufferedDataWriter infoWriter) {
        super(CommandName.ADD, CommandDescription.ADD, false, infoWriter);
        this.cityReader = cityReader;
    }

    @Override
    protected Request createRequest(String arg) {
        City city = cityReader.readCity();
        return new AddRequest(city);
    }
}