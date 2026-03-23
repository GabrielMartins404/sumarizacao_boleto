package com.bolto.bolto.services.interfaces;

public interface IEmailServices {
    void enviarEmailVerificacao(String emailDestino, String token);

    void enviarEmailResetSenha(String emailDestino, String token);
}
