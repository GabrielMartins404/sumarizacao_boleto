package com.bolto.bolto.domain.documento;

import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;

public record ResponseIADadosDTO(
        UUID documentoId,
        Long transacaoId,
        TipoDocumento tipoDocumento,
        float nivelConfianca,
        JsonNode dados) {

}
