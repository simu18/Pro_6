package ru.ifmo.se.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import ru.ifmo.se.model.City;
import java.util.List;

/**
 * Response for the 'filter_less_than_population_density' command, containing a list of filtered cities.
 */
@Data
@NoArgsConstructor
public class FilterResponse extends Response {
    private List<City> cities;

    public FilterResponse(List<City> cities) {
        super(true, "Элементы успешно отфильтрованы.");
        this.cities = cities;
    }
}