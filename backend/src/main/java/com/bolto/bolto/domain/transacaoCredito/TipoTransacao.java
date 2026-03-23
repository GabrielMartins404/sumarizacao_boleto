package com.bolto.bolto.domain.transacaoCredito;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
@AllArgsConstructor
@Getter
public enum TipoTransacao {
    COMPRA(0,"COMPRA"),
    CONSUMO(1,"CONSUMO"),
    ESTORNO_POR_ERRO(2,"ESTORNO_POR_ERRO"),
    BONUS(3,"BONUS");

    private Integer codigo;
    private String descricao;

    public static TipoTransacao getStatus(String tipoTransacao){
        if(Objects.isNull(tipoTransacao)){
            return null;
        }

        for(TipoTransacao transacao : TipoTransacao.values()){
            if(tipoTransacao.equals(transacao.descricao)){
                return transacao;
            }
        }

        throw new IllegalArgumentException("Tipo de transação "+ tipoTransacao+" inválido");
    }

    public static TipoTransacao getTipoTransacao(Integer codigo) {
        if (Objects.isNull(codigo)) {
            return null;
        }

        for (TipoTransacao transacao : TipoTransacao.values()) {
            if (transacao.getCodigo().equals(codigo)) {
                return transacao;
            }
        }

        throw new IllegalArgumentException("Código de tipo de transação " + codigo + " inválido");
    }
}
