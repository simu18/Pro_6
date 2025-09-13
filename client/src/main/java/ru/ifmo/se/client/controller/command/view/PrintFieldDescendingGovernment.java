package ru.ifmo.se.client.controller.command.view;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.PrintFieldDescendingGovernmentRequest;
import ru.ifmo.se.dto.response.PrintGovernmentResponse;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.model.Government;

import java.util.List;

public class PrintFieldDescendingGovernment extends AbstractCommand {

    public PrintFieldDescendingGovernment(BufferedDataWriter infoWriter) {
        super(CommandName.PRINT_FIELD_DESCENDING_GOVERNMENT, CommandDescription.PRINT_FIELD_DESCENDING_GOVERNMENT,
                false, infoWriter);
    }

    @Override
    protected Request createRequest(String arg) {
        return new PrintFieldDescendingGovernmentRequest();
    }

    @Override
    public void handleResponse(Response response) {
        if (response.isSuccess()) {
            PrintGovernmentResponse governmentsResponse = (PrintGovernmentResponse) response;
            List<Government> governments = governmentsResponse.getGovernments();

            if (governments.isEmpty()) {
                infoWriter.writeInfo("No government values found in the collection.");
            } else {
                infoWriter.writeInfo("Government field values in descending order:");
                governments.forEach(gov -> infoWriter.writeInfo("• " + gov));
            }
        } else {
            infoWriter.writeErrorMessage(response.getMessage());
        }
    }
}