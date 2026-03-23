package com.bolto.bolto.domain.beneficiario;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TipoPessoa {
    FISICA(0, "FISICA"),
    JURIDICA(1, "JURIDICA");

    private Integer codigo;
    private String descricao;

    public static TipoPessoa tipoPessoa(String documentoUsuario) {
        if (Objects.isNull(documentoUsuario)) {
            return null;
        }

        for (TipoPessoa documento : TipoPessoa.values()) {
            if (documentoUsuario.equals(documento.descricao)) {
                return documento;
            }
        }

        throw new IllegalArgumentException("Tipo de pessoa " + documentoUsuario + " inválido");
    }

    public static TipoPessoa getTipoPessoa(Integer codigo) {
        if (Objects.isNull(codigo)) {
            return null;
        }

        for (TipoPessoa perfil : TipoPessoa.values()) {
            if (perfil.getCodigo().equals(codigo)) {
                return perfil;
            }
        }

        throw new IllegalArgumentException("Código de pessoa " + codigo + " inválido");
    }
}
