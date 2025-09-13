package ru.ifmo.se.controller.command.modification;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.modification.ExitRequest; // client network exit DTO
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.service.dto.SaveRequest;              // server-side save DTO
import ru.ifmo.se.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.service.receiver.ModificationReceiver;

import java.io.File;

/**
 * Exit command:
 * - If invoked by a CLIENT ExitRequest (over the network): persist the collection and KEEP server running.
 * - If invoked from the SERVER console: persist the collection and TERMINATE the server process.
 */
public class ExitCommand extends AbstractCommand {
    private final ModificationReceiver modificationReceiver;
    private final BufferedDataWriter infoWriter;

    public ExitCommand(ModificationReceiver modificationReceiver, BufferedDataWriter infoWriter) {
        super(CommandName.EXIT, CommandDescription.EXIT);
        this.modificationReceiver = modificationReceiver;
        this.infoWriter = infoWriter;
    }

    @Override
    public Response execute(Request request) {
        final boolean isClientExit = (request instanceof ExitRequest);

        // Always try to persist first
        String saveMsg;
        try {
            saveCurrentCollection();
            saveMsg = "Collection saved successfully.";
        } catch (Exception e) {
            saveMsg = "Collection save failed: " + e.getMessage();
        }

        if (isClientExit) {
            // Client said it's exiting -> save only, keep server alive
            return ResponseBuilder.createSuccessResponse("Server: autosaved on client exit. " + saveMsg);
        } else {
            // Server console exit -> save and shut down
            infoWriter.writeMessage(saveMsg);
            infoWriter.writeMessage("Server is shutting down. Goodbye!");
            try { Thread.sleep(50L); } catch (InterruptedException ignored) {}
            System.exit(0);
            // Unreachable, but keeps compiler happy
            return ResponseBuilder.createSuccessResponse("Server is shutting down.");
        }
    }

    /** Reuse the existing SaveCommand to persist the collection. */
    private void saveCurrentCollection() {
        String path = System.getenv("FILE_PATH");
        if (path == null || path.isBlank()) {
            throw new IllegalStateException("FILE_PATH env var is not set.");
        }
        File dbFile = new File(path);
        SaveCommand saveCmd = new SaveCommand(modificationReceiver, dbFile, infoWriter);
        saveCmd.execute(new SaveRequest());
    }
}
