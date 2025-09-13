package ru.ifmo.se.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response for the 'help' command, containing a formatted help manual string.
 */
@Data
@NoArgsConstructor
public class HelpResponse extends Response {
    private String helpManual;

    public HelpResponse(String helpManual) {
        super(true, "Справка успешно получена.");
        this.helpManual = helpManual;
    }
}