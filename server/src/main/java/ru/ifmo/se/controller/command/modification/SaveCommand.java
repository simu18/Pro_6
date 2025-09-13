package ru.ifmo.se.controller.command.modification;

import com.google.gson.reflect.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.db.data.DatabaseDump;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.model.City;
import ru.ifmo.se.service.dto.SaveRequest;
import ru.ifmo.se.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.service.json.exceptions.JsonWritingException;
import ru.ifmo.se.service.json.writer.JsonWriter;
import ru.ifmo.se.service.receiver.ModificationReceiver;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;

/**
 * The SaveCommand is a server-side command that saves the collection to a file.
 * It is not accessible to clients. The command handles file permissions and
 * writes the collection data in JSON format, using a dedicated BufferedDataWriter for output.
 */
public class SaveCommand extends AbstractCommand {
    private static final Logger log = LoggerFactory.getLogger(SaveCommand.class);

    private final ModificationReceiver modificationReceiver;
    private final BufferedDataWriter infoWriter;
    private File dbFile;

    /**
     * Constructs a SaveCommand.
     *
     * @param modificationReceiver The receiver responsible for getting the collection data.
     * @param dbFile               The file where the data will be saved.
     * @param infoWriter           The writer used for outputting information to the console.
     */
    public SaveCommand(ModificationReceiver modificationReceiver, File dbFile, BufferedDataWriter infoWriter) {
        super(CommandName.SAVE, CommandDescription.SAVE);
        this.modificationReceiver = modificationReceiver;
        this.dbFile = dbFile;
        this.infoWriter = infoWriter;
    }

    /**
     * Executes the save command. This method is called internally by the server
     * and should not be invoked by a client request.
     *
     * @param request The request object (must be SaveRequest).
     * @return A Response object indicating the result of the save operation.
     */
    @Override
    public Response execute(Request request) {
        if (!(request instanceof SaveRequest)) {
            String msg = "Invalid request type for the '" + getName() + "' command.";
            infoWriter.writeErrorMessage(msg);
            log.warn(msg);
            return ResponseBuilder.createErrorResponse(msg);
        }

        // Permission / fallback handling
        if (!dbFile.canWrite()) {
            infoWriter.writeErrorMessage("No write permissions for the file: " + dbFile.getAbsolutePath());
            infoWriter.writeInfo("Attempting to save to a backup file.");
            log.warn("Primary file '{}' not writable. Attempting backupDatabase.json", dbFile.getAbsolutePath());
            try {
                dbFile = new File("backupDatabase.json");
                if (!dbFile.exists() && !dbFile.createNewFile()) {
                    String err = "Failed to create backup file.";
                    infoWriter.writeErrorMessage(err);
                    log.error(err);
                    return ResponseBuilder.createErrorResponse("Failed to save data due to file permissions.");
                }
            } catch (IOException e) {
                String err = "Error creating backup file: " + e.getMessage();
                infoWriter.writeErrorMessage(err);
                log.error("Backup creation failed", e);
                return ResponseBuilder.createErrorResponse(err);
            }
        }

        try {
            DatabaseDump<City> dump = modificationReceiver.getDump();
            Type dataType = new TypeToken<DatabaseDump<City>>() {}.getType();
            JsonWriter<DatabaseDump<City>> jsonWriter = new JsonWriter<>(dataType);

            log.info("Saving collection to {}", dbFile.getAbsolutePath());
            jsonWriter.writeToFile(dump, dbFile);

            infoWriter.writeInfo("Data successfully saved to file: " + dbFile.getAbsolutePath());
            log.info("Data successfully saved to {}", dbFile.getAbsolutePath());

            return ResponseBuilder.createSuccessResponse("Data successfully saved to file.");
        } catch (JsonWritingException e) {
            String err = "Error writing data to file: " + e.getMessage();
            infoWriter.writeErrorMessage(err);
            log.error("Error writing data to {}", dbFile.getAbsolutePath(), e);
            return ResponseBuilder.createErrorResponse(err);
        }
    }
}
