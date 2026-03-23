package com.bolto.bolto.services.exceptions;

// Você pode usar esta exceção para qualquer regra de negócio que for violada
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        // Passa a mensagem para a classe pai (RuntimeException)
        super(message);
    }
}