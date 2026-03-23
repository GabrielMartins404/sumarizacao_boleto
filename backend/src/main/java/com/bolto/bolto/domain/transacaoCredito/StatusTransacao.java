package com.bolto.bolto.domain.transacaoCredito;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
@AllArgsConstructor
@Getter
public enum StatusTransacao {
    PENDENTE(0,"PENDENTE"),
    CONCLUIDO(1,"CONCLUIDO"),
    FALHA(2,"FALHA");

    private Integer codigo;
    private String descricao;

    public static StatusTransacao getStatus(String status){
        if(Objects.isNull(status)){
            return null;
        }

        for(StatusTransacao transacao : StatusTransacao.values()){
            if(status.equals(transacao.descricao)){
                return transacao;
            }
        }

        throw new IllegalArgumentException("Status de transação "+ status+" inválido");
    }

    public static StatusTransacao getStatus(Integer codigo) {
        if (Objects.isNull(codigo)) {
            return null;
        }

        for (StatusTransacao transacao : StatusTransacao.values()) {
            if (transacao.getCodigo().equals(codigo)) {
                return transacao;
            }
        }

        throw new IllegalArgumentException("Código de tipo de transação " + codigo + " inválido");
    }
}
