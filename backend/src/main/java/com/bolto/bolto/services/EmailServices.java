package com.bolto.bolto.services;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.bolto.bolto.services.interfaces.IEmailServices;

@Service
@RequiredArgsConstructor
public class EmailServices implements IEmailServices {

    private final JavaMailSender mailSender;
    @Value("${app.frontend.url}")
    private String FRONTEND_URL; // URL do frontend (configurável por propriedades)

    @Async("emailExecutor")
    @Retryable(retryFor = { Exception.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void enviarEmailVerificacao(String emailDestino, String token) {
        String urlConfirmacao = FRONTEND_URL + "/verificar-email?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(emailDestino);
        message.setSubject("Confirme seu E-mail - Sirlab");
        message.setText("Obrigado por se registrar! Por favor, clique no link abaixo para ativar sua conta:\n"
                + urlConfirmacao);

        mailSender.send(message);
    }

    @Async("emailExecutor")
    @Retryable(retryFor = { Exception.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void enviarEmailResetSenha(String emailDestino, String token) {
        String urlReset = FRONTEND_URL + "/resetar-senha?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(emailDestino);
        message.setSubject("Recuperação de Senha - Sirlab");
        message.setText(
                "Você solicitou a recuperação de senha. Clique no link abaixo para definir uma nova senha (expira em 1 hora):\n"
                        + urlReset);

        mailSender.send(message);
    }
}
