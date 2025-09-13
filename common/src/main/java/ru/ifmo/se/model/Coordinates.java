package ru.ifmo.se.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class Coordinates implements Serializable {
    @Max(579)
    private long x;  //Максимальное значение поля: 579
    @NotNull
    private double y;  //Поле не может быть null
}



