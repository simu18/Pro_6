package ru.ifmo.se.client.controller.command.modification;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.RemoveHeadRequest;

public class RemoveHead extends AbstractCommand {

    public RemoveHead(BufferedDataWriter infoWriter) {
        super(CommandName.REMOVE_HEAD, CommandDescription.REMOVE_HEAD, false, infoWriter);
    }

    @Override
    protected Request createRequest(String arg) {
        return new RemoveHeadRequest();
    }
}