package ru.ifmo.se.client.controller.command.modification;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.ClearRequest;
import ru.ifmo.se.dto.response.Response;

public class ClearCommand extends AbstractCommand {

    public ClearCommand(BufferedDataWriter infoWriter) {
        super(CommandName.CLEAR, CommandDescription.CLEAR, false, infoWriter);
    }

    @Override
    protected Request createRequest(String arg) {
        return new ClearRequest();
    }

}