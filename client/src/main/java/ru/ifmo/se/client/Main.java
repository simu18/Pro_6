// Main.java остаётся без изменений
package ru.ifmo.se.client;

import ru.ifmo.se.client.service.NetworkService;
import ru.ifmo.se.client.service.io.writer.BufferedDataWriter;
import ru.ifmo.se.client.service.io.reader.Mode;

import java.io.IOException;

/**
 * Entry point of the client application.
 * This class initializes and starts the client, connecting to a server
 * specified by command-line arguments.
 */
public class Main {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;

    /**
     * Main method that starts the client application.
     * It checks for host and port command-line arguments.
     *
     * @param args command-line arguments (host, port)
     */
    public static void main(String[] args) {
        String host = DEFAULT_HOST;
        int port = DEFAULT_PORT;

        if (args.length >= 1) {
            host = args[0];
        }
        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port number provided. Using default port: " + DEFAULT_PORT);
            }
        }

        BufferedDataWriter infoWriter = new BufferedDataWriter(Mode.CONSOLE);
        try {
            infoWriter.writeInfo("Attempting to connect to the server at %s:%d...".formatted(host, port));
            NetworkService networkService = new NetworkService(host, port);
            infoWriter.writeInfo("Connection established successfully!");
            ClientRunner runner = new ClientRunner(networkService, infoWriter);
            runner.start();
        } catch (IOException e) {
            infoWriter.writeErrorMessage("Failed to connect to the server: " + e.getMessage());
        }
    }
}