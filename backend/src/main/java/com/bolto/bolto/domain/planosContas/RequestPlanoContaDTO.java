package com.bolto.bolto.domain.planosContas;

import jakarta.validation.constraints.NotBlank;

public record RequestPlanoContaDTO(
    @NotBlank(message = "O campo código é obrigatório")
    String codigo,
    @NotBlank(message = "O campo descrição é obrigatório")
    String descricao
) {
} 
