package ru.ifmo.se.controller.command.view;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.ShowRequest;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;
import ru.ifmo.se.dto.response.ShowResponse;
import ru.ifmo.se.model.City;
import ru.ifmo.se.service.receiver.ViewReceiver;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ShowCommand extends AbstractCommand {
    private final ViewReceiver viewReceiver;

    public ShowCommand(ViewReceiver viewReceiver) {
        super(CommandName.SHOW, CommandDescription.SHOW);
        this.viewReceiver = viewReceiver;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof ShowRequest)) {
            return ResponseBuilder.createErrorResponse(
                    "Invalid request type for the '" + getName() + "' command.");
        }

        Collection<City> cities = viewReceiver.findAll();

        // Всегда возвращаем один и тот же тип ответа
        List<City> sorted = cities.stream()
                .sorted(Comparator.comparingLong(City::getId))
                .collect(Collectors.toList());

        return new ShowResponse(sorted); // даже если список пуст
    }
}
