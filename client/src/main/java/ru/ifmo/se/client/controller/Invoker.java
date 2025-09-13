package ru.ifmo.se.client.controller;

import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.controller.command.CommandManager;
import ru.ifmo.se.client.controller.exceptions.CommandNotFound;
import ru.ifmo.se.client.service.NetworkService;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.dto.response.GeneralResponse;
import ru.ifmo.se.dto.response.Response;

import java.io.IOException;

public class Invoker {
    private final CommandManager commandManager;
    private final NetworkService networkService;
    private final BufferedDataWriter infoWriter;

    public Invoker(CommandManager commandManager, NetworkService networkService, BufferedDataWriter infoWriter) {
        this.commandManager = commandManager;
        this.networkService = networkService;
        this.infoWriter = infoWriter;
    }

    public void execute(String line) {
        ParsedCommand parsed = parseCommandLine(line);
        AbstractCommand command = commandManager.getCommand(parsed.commandName);

        if (command == null) {
            infoWriter.writeErrorMessage("Command with name '%s' does not exist. Use 'help' to see available commands.".formatted(parsed.commandName));
            return;
        }

        if (command.isLocalCommand()) {
            try {
                command.executeLocally(parsed.parameters);
            } catch (Exception e) {
                infoWriter.writeErrorMessage("Error executing local command: " + e.getMessage());
            }
        } else {
            Request request = command.prepareRequest(parsed.parameters);

            if (request == null) {
                return;
            }

//            try {
//                Response response = networkService.sendRequest(request);
//
//                command.handleResponse(response);
//            }
//            catch (IOException | ClassNotFoundException e) {
//                infoWriter.writeErrorMessage("An error occurred while communicating with the server: " + e.getMessage());
//            }
            try {
                Response response = networkService.sendRequest(request);

                // Check if it's an error response first
                if (response instanceof GeneralResponse generalResponse && !generalResponse.isSuccess()) {
                    infoWriter.writeErrorMessage("Error: " + generalResponse.getMessage());
                } else {
                    command.handleResponse(response);
                }
            } catch (IOException | ClassNotFoundException e) {
                infoWriter.writeErrorMessage("An error occurred while communicating with the server: " + e.getMessage());
            } catch (ClassCastException e) {
                infoWriter.writeErrorMessage("Protocol error: Received unexpected response type from server");
            }
        }
    }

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

    private static class ParsedCommand {
        String commandName;
        String parameters;

        ParsedCommand(String commandName, String parameters) {
            this.commandName = commandName;
            this.parameters = parameters;
        }
    }
}