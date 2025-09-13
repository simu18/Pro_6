package ru.ifmo.se.client.controller.command.view;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.HelpRequest;
import ru.ifmo.se.dto.response.HelpResponse;
import ru.ifmo.se.dto.response.Response;

public class HelpCommand extends AbstractCommand {

    public HelpCommand(BufferedDataWriter infoWriter) {
        super(CommandName.HELP, CommandDescription.HELP, false, infoWriter);
    }

    @Override
    protected Request createRequest(String arg) {
        return new HelpRequest();
    }

    @Override
    public void handleResponse(Response response) {
        if (response.isSuccess()) {
            HelpResponse helpResponse = (HelpResponse) response;
            infoWriter.writeInfo(helpResponse.getHelpManual());
        } else {
            infoWriter.writeErrorMessage(response.getMessage());
        }
    }
}