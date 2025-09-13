package ru.ifmo.se.dto.request.modification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.ifmo.se.dto.request.Request;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoveAllByPopulationDensityRequest extends Request {
    private long populationDensity;
}