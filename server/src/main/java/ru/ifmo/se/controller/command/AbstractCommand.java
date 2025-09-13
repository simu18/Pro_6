package ru.ifmo.se.controller.command;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.response.Response;

/**
 * Abstract base class for commands, implementing the Command pattern.
 * Each command has a name, description, and may require an argument.
 *
 */

@Data
@RequiredArgsConstructor
public abstract class AbstractCommand {
    private final String name;
    private final String description;

    public abstract Response execute(Request request);
}