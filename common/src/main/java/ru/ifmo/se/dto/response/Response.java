package ru.ifmo.se.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * The base class for all server responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class Response implements Serializable {
    private boolean success;
    private String message;
}