package ru.ifmo.se.client.controller.command.view;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.utils.CityOutputHelper;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.HeadRequest;
import ru.ifmo.se.dto.response.HeadResponse;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.model.City;

public class HeadCommand extends AbstractCommand {
    private final CityOutputHelper cityOutputHelper;

    public HeadCommand(BufferedDataWriter infoWriter) {
        super(CommandName.HEAD, CommandDescription.HEAD, false, infoWriter);
        this.cityOutputHelper = new CityOutputHelper(infoWriter);
    }

    @Override
    protected Request createRequest(String arg) {
        // Head command does not require arguments
        return new HeadRequest();
    }

    @Override
    public void handleResponse(Response response) {
        if (response.isSuccess()) {
            HeadResponse headResponse = (HeadResponse) response;
            City firstCity = headResponse.getCity();

            if (firstCity != null) {
                cityOutputHelper.showCity(firstCity);
            } else {
                infoWriter.writeInfo("The collection is empty.");
            }
        } else {
            infoWriter.writeErrorMessage(response.getMessage());
        }
    }
}