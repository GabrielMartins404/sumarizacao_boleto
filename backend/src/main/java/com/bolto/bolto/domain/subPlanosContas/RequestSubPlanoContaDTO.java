package com.bolto.bolto.domain.subPlanosContas;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RequestSubPlanoContaDTO(
    @NotBlank(message = "O campo código é obrigatório")
    String codigo,
    @NotBlank(message = "O campo descrição é obrigatório")
    String descricao,
    @NotNull(message = "O campo plano conta id é obrigatório")
    Long planoContaId,
    @NotBlank(message = "O campo descrição semântica é obrigatório")
    String descricaoSemantica
) {
} 
