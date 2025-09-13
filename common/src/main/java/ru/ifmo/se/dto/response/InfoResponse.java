package ru.ifmo.se.dto.response;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Response for the 'info' command, containing a formatted information string about the collection.
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public final class InfoResponse extends Response {
    private String infoString;

    public InfoResponse(String infoString) {
        super(true, "Информация о коллекции успешно получена.");
        this.infoString = infoString;
    }
}