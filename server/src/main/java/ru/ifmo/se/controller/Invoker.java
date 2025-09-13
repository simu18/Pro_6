package ru.ifmo.se.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.controller.command.CommandManager;
import ru.ifmo.se.controller.exceptions.CommandNotFound;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.response.Response;

/**
 * The Invoker class is responsible for invoking commands based on a given input line.
 * It interacts with the CommandManager to retrieve the appropriate command and execute it.
 */
public class Invoker {
    private static final Logger log = LoggerFactory.getLogger(Invoker.class);

    private final CommandManager commandManager;

    /**
     * Constructs an Invoker with the specified CommandManager.
     *
     * @param commandManager The CommandManager that manages available commands.
     */
    public Invoker(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    /**
     * Executes a command based on the given request object.
     *
     * @throws CommandNotFound If the command is not found in the CommandManager.
     */
    public Response execute(Request request) {
        String reqType = (request == null) ? "<null>" : request.getClass().getSimpleName();
        try {
            AbstractCommand command = commandManager.getCommand(request.getClass());
            String cmdName = command.getName();
            log.debug("Dispatching command: {} (from request: {})", cmdName, reqType);

            Response resp = command.execute(request);

            log.debug("Command {} executed successfully.", cmdName);
            return resp;
        } catch (CommandNotFound e) {
            log.error("Command not found for request type {}: {}", reqType, e.toString());
            throw e; // keep existing behavior
        } catch (RuntimeException e) {
            log.error("Execution failed for request type {}: {}", reqType, e.toString(), e);
            throw e; // keep existing behavior
        }
    }

    /**
     * Parses the command line into a command name and parameters.
     */
    @SuppressWarnings("unused")
    private ParsedCommand parseCommandLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new CommandNotFound("Empty command. Use 'help' to see available commands.");
        }

        String trimmedLine = line.trim();
        int firstSpaceIndex = trimmedLine.indexOf(" ");

        if (firstSpaceIndex == -1) {
            return new ParsedCommand(trimmedLine, null);
        } else {
            String name = trimmedLine.substring(0, firstSpaceIndex);
            String params = trimmedLine.substring(firstSpaceIndex + 1).trim();
            return new ParsedCommand(name, params);
        }
    }

    /**
     * A helper class that holds the parsed command name and parameters.
     */
    private static class ParsedCommand {
        String commandName;
        String parameters;

        ParsedCommand(String commandName, String parameters) {
            this.commandName = commandName;
            this.parameters = parameters;
        }
    }
}
