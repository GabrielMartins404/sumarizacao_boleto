package com.bolto.bolto.services.exceptions;

// Você pode usar esta exceção para qualquer regra de negócio que for violada
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        // Passa a mensagem para a classe pai (RuntimeException)
        super(message);
    }
}
