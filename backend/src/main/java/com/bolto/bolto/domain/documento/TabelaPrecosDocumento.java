package com.bolto.bolto.domain.documento;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum TabelaPrecosDocumento {
    
    DOCUMENTO_PDF(1, "application/pdf"),
    IMAGEM(2, "image/jpeg", "image/png");

    private final Integer custoEmCreditos;
    private final String[] contentTypes;

    TabelaPrecosDocumento(Integer custoEmCreditos, String... contentTypes) {
        this.custoEmCreditos = custoEmCreditos;
        this.contentTypes = contentTypes;
    }

    public static Integer calcularCustoPorTipo(String contentType) {
        return Arrays.stream(values())
                .filter(tipo -> Arrays.asList(tipo.contentTypes).contains(contentType))
                .findFirst()
                .map(TabelaPrecosDocumento::getCustoEmCreditos)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de arquivo não suportado para cobrança: " + contentType));
    }
}
