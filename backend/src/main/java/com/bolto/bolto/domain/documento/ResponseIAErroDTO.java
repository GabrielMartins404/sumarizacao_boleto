package com.bolto.bolto.domain.documento;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ResponseIAErroDTO(
        String documentoId,
        Long transacaoId) {

}
