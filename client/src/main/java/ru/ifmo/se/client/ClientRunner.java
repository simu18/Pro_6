package ru.ifmo.se.client;

import ru.ifmo.se.client.controller.Invoker;
import ru.ifmo.se.client.controller.command.CommandManager;
import ru.ifmo.se.client.controller.exceptions.CommandNotFound;
import ru.ifmo.se.client.controller.exceptions.RecursionException;
import ru.ifmo.se.client.service.NetworkService;
import ru.ifmo.se.client.service.io.exceptions.ScriptDataReadException;
import ru.ifmo.se.client.service.io.reader.BufferedDataReader;
import ru.ifmo.se.client.service.io.reader.DataReader;
import ru.ifmo.se.client.service.io.reader.Mode;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Objects;

/**
 * Main application runner for the client.
 * Manages the command processing loop for either console or file mode.
 */
public class ClientRunner {
    private final DataReader dataReader;
    private final BufferedDataWriter infoWriter;
    private final Invoker invoker;
    private final Mode mode;
    private File scriptFile = null;

    /**
     * Initializes the client runner with a network service and default console I/O.
     */
    public ClientRunner(NetworkService networkService, BufferedDataWriter infoWriter) {
        this.infoWriter = infoWriter;
        this.mode = Mode.CONSOLE;
        this.dataReader = new BufferedDataReader(new BufferedReader(new InputStreamReader(System.in)));
        CommandManager commandManager = new CommandManager(this.infoWriter, dataReader, this.mode, scriptFile, networkService);
        this.invoker = new Invoker(commandManager, networkService, infoWriter);
    }

    /**
     * Initializes the client runner for script file processing.
     */
    public ClientRunner(NetworkService networkService, DataReader dataReader, BufferedDataWriter infoWriter, File scriptFile) {
        this.dataReader = dataReader;
        this.infoWriter = infoWriter;
        this.scriptFile = scriptFile;
        this.mode = Mode.FILE;
        CommandManager commandManager = new CommandManager(this.infoWriter, dataReader, this.mode, scriptFile, networkService);
        this.invoker = new Invoker(commandManager, networkService, infoWriter);
    }

    /**
     * Starts the command processing loop.
     */
    public void start() {
        infoWriter.writeMessage("Use 'help' to see available commands.");
        runProcess();
    }

    /**
     * Runs the command processing loop.
     */
    public void runProcess() {
        while (true) {
            if (mode.equals(Mode.CONSOLE)) {
                infoWriter.writeLineWithoutSpace("> ");
            }
            try {
                String input = dataReader.readLine();
                if (mode.equals(Mode.FILE)) {
                    if (input == null) break;
                    if (Objects.equals(input, "")) continue;
                    infoWriter.writeDebugMessage(String.format("Executing command from script (line %d): %s",
                            dataReader.getLastReadLineNumber(), input));
                }
                invoker.execute(input);
            } catch (RecursionException e) {
                infoWriter.writeErrorMessage(e.getMessage());
                break;
            } catch (ScriptDataReadException e) {
                infoWriter.writeDebugMessage(e.getMessage());
                break;
            } catch (CommandNotFound e) {
                infoWriter.writeDebugMessage(e.getMessage());
            }
        }
    }
}