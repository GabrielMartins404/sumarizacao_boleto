package com.bolto.bolto.domain.boleto;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum StatusPagamento {
    EM_ABERTO(0, "EM_ABERTO"),
    PAGO(1, "PAGO");
    private Integer codigo;
    private String descricao;

    public static StatusPagamento getStatus(String statusVencimento) {
        if (Objects.isNull(statusVencimento)) {
            return null;
        }

        for (StatusPagamento status : StatusPagamento.values()) {
            if (statusVencimento.equals(status.descricao)) {
                return status;
            }
        }

        throw new IllegalArgumentException("Perfil " + statusVencimento + " de usuário inválido");
    }

    public static StatusPagamento getStatus(Integer codigo) {
        if (Objects.isNull(codigo)) {
            return null;
        }

        for (StatusPagamento status : StatusPagamento.values()) {
            if (status.getCodigo().equals(codigo)) {
                return status;
            }
        }

        throw new IllegalArgumentException("Código de perfil " + codigo + " inválido");
    }
}
