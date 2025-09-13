package ru.ifmo.se.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response for add command.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddResponse extends Response {
    private long createdId;
    
    public AddResponse(boolean success, long createdId, String errorMessage) {
        super(success, errorMessage);
        this.createdId = createdId;
    }
} 