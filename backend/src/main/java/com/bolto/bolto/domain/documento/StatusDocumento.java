package com.bolto.bolto.domain.documento;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum StatusDocumento {
    PENDENTE(0, "PENDENTE"),
    CONCLUIDO(1, "CONCLUIDO"),
    FALHA(2, "FALHA");

    private Integer codigo;
    private String descricao;

    public static StatusDocumento getStatus(String status) {
        if (Objects.isNull(status)) {
            return null;
        }

        for (StatusDocumento documento : StatusDocumento.values()) {
            if (status.equals(documento.descricao)) {
                return documento;
            }
        }

        throw new IllegalArgumentException("Status de documento " + status + " inválido");
    }

    public static StatusDocumento getStatus(Integer codigo) {
        if (Objects.isNull(codigo)) {
            return null;
        }

        for (StatusDocumento documento : StatusDocumento.values()) {
            if (documento.getCodigo().equals(codigo)) {
                return documento;
            }
        }

        throw new IllegalArgumentException("Código de status de documento " + codigo + " inválido");
    }
}
