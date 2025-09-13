package ru.ifmo.se.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import ru.ifmo.se.model.Government;
import java.util.List;

/**
 * Response for the 'print_field_descending_government' command, containing a list of Government values.
 */
@Data
@NoArgsConstructor
public class PrintGovernmentResponse extends Response {
    private List<Government> governments;

    public PrintGovernmentResponse(List<Government> governments) {
        super(true, "Значения поля government успешно получены.");
        this.governments = governments;
    }
}