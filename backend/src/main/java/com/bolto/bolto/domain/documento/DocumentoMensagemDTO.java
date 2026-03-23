package com.bolto.bolto.domain.documento;

import java.util.UUID;

public record DocumentoMensagemDTO(
        UUID documentoId,
        Long transacaoId,
        String urlMinio,
        String nomeArquivo) {

}
