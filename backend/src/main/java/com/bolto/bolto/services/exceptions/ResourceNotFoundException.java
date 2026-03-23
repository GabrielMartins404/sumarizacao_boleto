package com.bolto.bolto.services.exceptions;

// Você pode usar esta exceção para qualquer regra de negócio que for violada
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        // Passa a mensagem para a classe pai (RuntimeException)
        super(message);
    }
}
