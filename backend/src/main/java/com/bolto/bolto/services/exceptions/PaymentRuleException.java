package com.bolto.bolto.services.exceptions;

// Você pode usar esta exceção para qualquer regra de negócio que for violada
public class PaymentRuleException extends RuntimeException {

    public PaymentRuleException(String message) {
        // Passa a mensagem para a classe pai (RuntimeException)
        super(message);
    }
}
