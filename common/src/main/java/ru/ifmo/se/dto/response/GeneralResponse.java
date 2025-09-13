package ru.ifmo.se.dto.response;

/**
 * Represents a general-purpose response with a success status and message.
 * Used for commands like add, clear, save, etc.
 */
public class GeneralResponse extends Response {
    public GeneralResponse(boolean success, String message) {
        super(success, message);
    }
}