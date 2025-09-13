package ru.ifmo.se.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import ru.ifmo.se.model.City;

/**
 * Response for the 'head' and 'remove_head' commands, containing a single City object.
 */
@Data
@NoArgsConstructor
public class HeadResponse extends Response {
    private City city;

    public HeadResponse(City city) {
        super(true, "Первый элемент успешно получен.");
        this.city = city;
    }
}