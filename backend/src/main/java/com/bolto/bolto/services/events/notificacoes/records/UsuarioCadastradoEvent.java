package com.bolto.bolto.services.events.notificacoes.records;

public record UsuarioCadastradoEvent(String email, String tokenVerificacao) {}