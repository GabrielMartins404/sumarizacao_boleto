package com.bolto.bolto.domain.documento;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TipoDocumento {
    BOLETO(0, "BOLETO"),
    COMPROVANTE(1, "COMPROVANTE");

    private Integer codigo;
    private String descricao;

    public static TipoDocumento getTipo(String tipo) {
        if (Objects.isNull(tipo)) {
            return null;
        }

        for (TipoDocumento documento : TipoDocumento.values()) {
            if (tipo.equals(documento.descricao)) {
                return documento;
            }
        }

        throw new IllegalArgumentException("Tipo de documento " + tipo + " inválido");
    }

    public static TipoDocumento getTipo(Integer codigo) {
        if (Objects.isNull(codigo)) {
            return null;
        }

        for (TipoDocumento documento : TipoDocumento.values()) {
            if (documento.getCodigo().equals(codigo)) {
                return documento;
            }
        }

        throw new IllegalArgumentException("Código de status de documento " + codigo + " inválido");
    }
}
