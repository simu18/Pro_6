package ru.ifmo.se;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * The main entry point for the server application.
 * <p>
 * This class handles the initial setup, including parsing command-line arguments
 * for the port and validating the database file path from an environment variable.
 * </p>
 */
public class Server {

    private static final Logger log = LoggerFactory.getLogger(Server.class);

    /**
     * The main method that starts the server.
     * <p>
     * It expects one command-line argument: the port number. The path to the database
     * file is retrieved from the {@code FILE_PATH} environment variable.
     * </p>
     *
     * @param args The command-line arguments: port number.
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -jar server.jar <port>");
            log.error("Invalid arguments. Expected 1 arg (port).");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(args[0]);
            // Fixed: message said 0..65535; enforce that range.
            if (port < 0 || port > 65535) {
                System.err.println("Invalid port number. Port must be between 0 and 65535.");
                log.error("Port {} out of range [0,65535].", port);
                return;
            }
        } catch (NumberFormatException e) {
            System.err.println("Invalid port number format. Please provide a valid integer.");
            log.error("Port parse error for '{}': {}", args[0], e.toString());
            return;
        }

        String filePath = System.getenv("FILE_PATH");
        if (filePath == null || filePath.isBlank()) {
            System.err.println("Environment variable FILE_PATH is not set. Please set the path to the database file.");
            log.error("FILE_PATH is not set; aborting start.");
            return;
        }

        File dbFile = new File(filePath);
        log.info("Server starting on port {}", port);
        log.info("FILE_PATH = {}", dbFile.getAbsolutePath());
        System.out.printf("Starting server on port %d with database file: %s%n",
                port, dbFile.getAbsolutePath());

        ServerRunner serverRunner = new ServerRunner(port, dbFile);
        log.info("Delegating to ServerRunner.start()");
        serverRunner.start(); // typically blocks in the event loop
        log.info("ServerRunner.start() returned (server stopped).");
    }
}
