package com.bolto.bolto.services.events.notificacoes;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import com.bolto.bolto.services.EmailServices;
import com.bolto.bolto.services.events.notificacoes.records.RecuperacaoSenhaSolicitadaEvent;
import com.bolto.bolto.services.events.notificacoes.records.UsuarioCadastradoEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class NotificacaoListener {

    private final EmailServices emailServices;

    @EventListener
    @Async // Importante para não travar o cadastro
    public void handleNovoUsuario(UsuarioCadastradoEvent event) {
        emailServices.enviarEmailVerificacao(
                event.email(),
                event.tokenVerificacao());
    }

    @EventListener
    @Async
    public void handleRecuperacaoSenha(RecuperacaoSenhaSolicitadaEvent event) {
        emailServices.enviarEmailResetSenha(
                event.email(),
                event.tokenReset());
    }

}