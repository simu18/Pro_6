package ru.ifmo.se.client.controller.command.view;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.InfoRequest;

public class InfoCommand extends AbstractCommand {

    public InfoCommand(BufferedDataWriter infoWriter) {
        super(CommandName.INFO, CommandDescription.INFO, false, infoWriter);
    }

    @Override
    protected Request createRequest(String arg) {
        return new InfoRequest();
    }
}