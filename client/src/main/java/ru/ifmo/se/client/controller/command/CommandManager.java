package ru.ifmo.se.client.controller.command;

import ru.ifmo.se.client.controller.command.modification.*;
import ru.ifmo.se.client.controller.command.view.*;
import ru.ifmo.se.client.service.NetworkService;
import ru.ifmo.se.client.service.io.reader.DataReader;
import ru.ifmo.se.client.service.io.reader.Mode;
import ru.ifmo.se.client.service.io.utils.CityOutputHelper;
import ru.ifmo.se.client.service.io.utils.CityReader;
import ru.ifmo.se.client.service.io.utils.CityReaderImpl;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.config.CommandName;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The CommandManager class is responsible for managing and executing commands in the client application.
 * It stores all available commands and handles their initialization and retrieval based on the command name.
 */
public class CommandManager {
    private final Map<String, AbstractCommand> allCommands = new HashMap<>();
    private final BufferedDataWriter infoWriter;
    private final DataReader dataReader;
    private final Mode mode;
    private final NetworkService networkService;
    /**
     * Constructs a CommandManager with the given parameters.
     *
     * @param infoWriter The writer used for outputting information.
     * @param dataReader The reader used for reading user input.
     * @param mode       The mode of operation (CONSOLE or FILE).
     * @param dbFilePath The file path for the database.
     */
    public CommandManager(BufferedDataWriter infoWriter, DataReader dataReader, Mode mode, File dbFilePath, NetworkService networkService) {
        this.infoWriter = infoWriter;
        this.dataReader = dataReader;
        this.mode = mode;
        this.networkService = networkService;
        initializeAllCommand();
    }

    /**
     * Retrieves a command by its name.
     *
     * @param nameCommand The name of the command to retrieve.
     * @return The AbstractCommand associated with the given name, or null if no command is found.
     */
    public AbstractCommand getCommand(String nameCommand) {
        return allCommands.get(nameCommand);
    }

    /**
     * Initializes all available commands by creating instances of them
     * and adding them to the allCommands map.
     */
    private void initializeAllCommand() {
        CityReader cityReader = new CityReaderImpl(dataReader, infoWriter, mode);
        CityOutputHelper outputHelper = new CityOutputHelper(infoWriter);
        CommandManager commandManager = this; // Self-reference for ExecuteScriptCommand

        AddCommand add = new AddCommand(cityReader, infoWriter);
        ClearCommand clear = new ClearCommand(infoWriter);
        ExecuteScriptCommand executeScript = new ExecuteScriptCommand(infoWriter, networkService);
        ExitCommand exit = new ExitCommand(infoWriter);
        RemoveByIdCommand removeById = new RemoveByIdCommand(infoWriter);
        RemoveHead removeFirst = new RemoveHead(infoWriter);
        RemoveAllByPopulationDensityCommand removeAllByPopulationDensityCommand = new RemoveAllByPopulationDensityCommand(infoWriter);
        UpdateCommand update = new UpdateCommand(cityReader, infoWriter);
        HelpCommand helpCommand = new HelpCommand(infoWriter);
        InfoCommand info = new InfoCommand(infoWriter);
        PrintFieldDescendingGovernment printFieldDescendingGovernment = new PrintFieldDescendingGovernment(infoWriter);
        ShowCommand show = new ShowCommand(infoWriter);
        AddIfMaxCommand addIfMaxCommand = new AddIfMaxCommand(cityReader, infoWriter);
        HeadCommand headCommand = new HeadCommand(infoWriter);
        FilterLessThanPopulationDensityCommand filterLessThanPopulationDensityCommand = new FilterLessThanPopulationDensityCommand(infoWriter, outputHelper);

        // Initialize and store commands
        List<AbstractCommand> commands = Stream.of(
                add,
                clear,
                executeScript,
                exit,
                removeById,
                removeFirst,
                removeAllByPopulationDensityCommand,
                update,
                helpCommand,
                info,
                printFieldDescendingGovernment,
                show,
                filterLessThanPopulationDensityCommand,
                headCommand,
                addIfMaxCommand
        ).toList();

        commands.forEach(command -> allCommands.put(command.getName(), command));
    }
}