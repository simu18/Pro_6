package ru.ifmo.se.dto.request.modification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.ifmo.se.dto.request.Request;
import ru.ifmo.se.model.City;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddRequest extends Request {
    private City city;
}