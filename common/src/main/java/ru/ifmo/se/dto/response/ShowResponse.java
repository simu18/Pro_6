package ru.ifmo.se.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import ru.ifmo.se.model.City;
import java.util.List;

/**
 * Response for the 'show' command, containing a list of all cities in the collection.
 */
@Data
@NoArgsConstructor
public class ShowResponse extends Response {
    private List<City> cities;

    public ShowResponse(List<City> cities) {
        super(true, "Коллекция успешно отображена.");
        this.cities = cities;
    }
}