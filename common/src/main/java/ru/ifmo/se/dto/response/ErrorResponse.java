package ru.ifmo.se.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response for error cases.
 */
@Data
@Builder
@NoArgsConstructor
public class ErrorResponse extends Response {
    
    public ErrorResponse(boolean success, String errorMessage) {
        super(success, errorMessage);
    }
    
    public static ErrorResponse error(String message) {
        return new ErrorResponse(false, message);
    }
    
    public static ErrorResponse success() {
        return new ErrorResponse(true, null);
    }
} 