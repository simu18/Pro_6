package ru.ifmo.se.client.controller.command.modification;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.ExitRequest;
import ru.ifmo.se.dto.response.Response;

public class ExitCommand extends AbstractCommand {

    public ExitCommand(BufferedDataWriter infoWriter) {
        // keep your original flags
        super(CommandName.EXIT, CommandDescription.EXIT, false, infoWriter);
    }

    @Override
    public Request createRequest(String arg) {
        // Send a small request so the server can persist before we quit
        return new ExitRequest();
    }

    @Override
    public void handleResponse(Response response) {
        // Show server acknowledgement if present
        if (response != null) {
            // If your Response has a dedicated message getter, prefer that:
            // infoWriter.writeMessage(response.getMessage());
            infoWriter.writeMessage(response.toString());
        }
        infoWriter.writeMessage("Goodbye! Shutting down the client.");
        System.exit(0);
    }

    // Optional fallback if something else in your code calls this directly
    public void executeLocally() {
        infoWriter.writeMessage("Goodbye! Shutting down the client.");
        System.exit(0);
    }
}
