package ru.ifmo.se.dto.request.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.ifmo.se.dto.request.Request;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FilterLessThanPopulationDensityRequest extends Request {
    private long populationDensity;
}