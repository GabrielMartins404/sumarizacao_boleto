package com.bolto.bolto.domain.carteira;

import java.util.UUID;

public record RequestAtualizaCarteiraDTO(
        Long id,
        String motivo,
        Integer quantidade,
        UUID documentoId) {
    public static RequestAtualizaCarteiraDTO fromEntity(Carteira carteira, Integer quantidade, String motivo,
            UUID documentoId) {
        return new RequestAtualizaCarteiraDTO(carteira.getId(), motivo, quantidade, documentoId);
    }
}
