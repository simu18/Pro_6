package ru.ifmo.se.client.controller.command.view;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.utils.CityOutputHelper;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.ShowRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ShowResponse;
import ru.ifmo.se.model.City;

import java.util.Collection;

public class ShowCommand extends AbstractCommand {
    private final CityOutputHelper cityOutputHelper;

    public ShowCommand(BufferedDataWriter infoWriter) {
        super(CommandName.SHOW, CommandDescription.SHOW, false, infoWriter);
        this.cityOutputHelper = new CityOutputHelper(infoWriter);
    }

    @Override
    protected Request createRequest(String arg) {
        return new ShowRequest();
    }

    @Override
    public void handleResponse(Response response) {
        if (response.isSuccess()) {
            ShowResponse showResponse = (ShowResponse) response;
            Collection<City> cities = showResponse.getCities();
            cityOutputHelper.showCollectionCity(cities);
        } else {
            infoWriter.writeErrorMessage(response.getMessage());
        }
    }
}