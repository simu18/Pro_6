package ru.ifmo.se.client.controller.command.modification;

import ru.ifmo.se.client.ClientRunner;
import ru.ifmo.se.client.controller.command.AbstractCommand;
import ru.ifmo.se.client.controller.exceptions.RecursionException;
import ru.ifmo.se.client.service.NetworkService;
import ru.ifmo.se.client.service.io.exceptions.RuntimeIOException;
import ru.ifmo.se.client.service.io.reader.BufferedDataReader;
import ru.ifmo.se.client.service.io.reader.Mode;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandDescription;
import ru.ifmo.se.client.config.CommandName;
import ru.ifmo.se.dto.request.Request;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

public class ExecuteScriptCommand extends AbstractCommand {
    private final static Set<String> executedScripts = new HashSet<>();
    private final NetworkService networkService;

    public ExecuteScriptCommand(BufferedDataWriter infoWriter, NetworkService networkService) {
        super(CommandName.EXECUTE_SCRIPT, CommandDescription.EXECUTE_SCRIPT, true, true, infoWriter);
        this.networkService = networkService;
    }

    @Override
    protected Request createRequest(String arg) {
        // This method is not used for local commands, so we can return null.
        return null;
    }

    @Override
    public void executeLocally(String param) {
        File script = new File(param);
        if (!script.exists()) {
            infoWriter.writeErrorMessage("File does not exist: " + param);
            return;
        }
        if (!script.canRead()) {
            infoWriter.writeErrorMessage("No read permissions for the file: " + param);
            return;
        }

        if (executedScripts.contains(param)) {
            throw new RecursionException("Do you want to break the system with recursion?");
        }

        executedScripts.add(param);
        infoWriter.writeInfo("Starting to execute the script from the file at path %s".formatted(param));
        long start = System.currentTimeMillis();

        try (BufferedReader reader = new BufferedReader(new FileReader(script))) {
            BufferedDataReader dataReader = new BufferedDataReader(reader);
            BufferedDataWriter dataWriter = new BufferedDataWriter(Mode.FILE);
            ClientRunner runner = new ClientRunner(networkService, dataReader, dataWriter, script);
            runner.runProcess();
        } catch (IOException e) {
            throw new RuntimeIOException(e.getMessage(), e);
        } finally {
            executedScripts.remove(param);
            long end = System.currentTimeMillis();
            String duration = formatDuration(end - start);
            infoWriter.writeMessage("Execution of the script at path %s completed in %s".formatted(param, duration));
        }
    }

    private String formatDuration(long durationMillis) {
        Duration duration = Duration.ofMillis(durationMillis);
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();
        long millis = duration.toMillisPart();
        return String.format("%d hours, %d minutes, %d seconds, %d milliseconds", hours, minutes, seconds, millis);
    }
}