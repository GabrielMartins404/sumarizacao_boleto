package com.bolto.bolto.exceptions;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true) // Faz o Lombok incluir os campos da classe pai
public class ValidationErrorResponse extends ErrorResponse {
    
    private List<String> validationErrors; // Lista de erros de validação

    public ValidationErrorResponse(
        int status,
        String error, 
        String message, 
        String path, 
        String specialCode,
        LocalDateTime timestamp, 
        List<String> validationErrors
        ) {
        super(status, error, message, path, specialCode, timestamp);
        this.validationErrors = validationErrors;
    }
}