package ru.ifmo.se.model;

import jakarta.validation.constraints.Max;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@AllArgsConstructor
public class Human implements Serializable {
    @Max(0)
    private long height; //Значение поля должно быть больше 0
    private java.util.Date birthday;
}