package ru.ifmo.se.client.controller.command.modification;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.RemoveByIdRequest;

public class RemoveByIdCommand extends AbstractCommand {

    public RemoveByIdCommand(BufferedDataWriter infoWriter) {
        super(CommandName.REMOVE_BY_ID, CommandDescription.REMOVE_BY_ID, true, infoWriter);
    }

    @Override
    protected Request createRequest(String arg) {
        try {
            long id = Long.parseLong(arg);
            return new RemoveByIdRequest(id);
        } catch (NumberFormatException e) {
            infoWriter.writeErrorMessage("Error parsing the ID. Make sure the ID is an integer.");
            return null;
        }
    }
}