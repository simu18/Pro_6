package ru.ifmo.se.controller.command.view;

import ru.ifmo.se.config.CommandDescription;
import ru.ifmo.se.config.CommandName;
import ru.ifmo.se.controller.command.AbstractCommand;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.request.view.HelpRequest;
import ru.ifmo.se.dto.response.HelpResponse;
import ru.ifmo.se.dto.response.Response;
import ru.ifmo.se.dto.response.ResponseBuilder;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * The HelpCommand displays a list of all available commands for the client
 * with their descriptions. It is adapted for a client-server architecture,
 * where the server generates the help manual and sends it to the client.
 */
public class HelpCommand extends AbstractCommand {
    private final String helpManual;

    /**
     * Constructs a HelpCommand by generating a help manual from a map of all available commands.
     *
     * @param clientCommands A map of all commands available to the client,
     * where the key is the command name and the value is the command instance.
     */
    public HelpCommand(Map<String, AbstractCommand> clientCommands) {
        super(CommandName.HELP, CommandDescription.HELP);
        this.helpManual = prepareHelpManual(clientCommands);
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof HelpRequest)) {
            return ResponseBuilder.createErrorResponse("Invalid request type for the '" + getName() + "' command.");
        }
        return new HelpResponse(helpManual);
    }

    /**
     * Prepares a manual containing descriptions of all available commands for the client.
     *
     * @param clientCommands A map of all available commands.
     * @return A string containing the names and descriptions of all commands.
     */
    private String prepareHelpManual(Map<String, AbstractCommand> clientCommands) {
        return clientCommands.entrySet().stream()
                .map(entry -> entry.getKey() + " : " + entry.getValue().getDescription())
                .collect(Collectors.joining("\n"));
    }
}