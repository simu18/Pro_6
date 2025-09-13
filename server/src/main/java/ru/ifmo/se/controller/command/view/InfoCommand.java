package ru.ifmo.se.controller.command.view;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.db.data.DatabaseMetaData;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.InfoRequest;
import ru.ifmo.se.dto.response.InfoResponse;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.service.receiver.ViewReceiver;

import java.time.format.DateTimeFormatter;

public class InfoCommand extends AbstractCommand {
    private final ViewReceiver viewReceiver;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public InfoCommand(ViewReceiver viewReceiver) {
        super(CommandName.INFO, CommandDescription.INFO);
        this.viewReceiver = viewReceiver;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof InfoRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for the '" + getName() + "' command.");
        }

        DatabaseMetaData metaData = viewReceiver.getMetaData();
        String infoString = formatDatabaseMetaData(metaData);
        return new InfoResponse(infoString);
    }

    private String formatDatabaseMetaData(DatabaseMetaData metaData) {
        StringBuilder sb = new StringBuilder();
        sb.append("Collection type: ").append(metaData.getClazz().getSimpleName()).append(System.lineSeparator());
        sb.append("Creation date: ").append(metaData.getLocalDateTime().format(formatter))
                .append(System.lineSeparator());
        sb.append("Number of elements: ").append(metaData.getSize());
        return sb.toString();
    }
}