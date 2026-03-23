package com.bolto.bolto.domain.usuario;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RequestPromoverUsuario(
    @NotNull(message = "É obrigatório a seleção de um usuário para alteração")
    Long usuarioId,

    @NotNull(message = "O perfil do usuário precisa ser obrigatoriamente informado")
    @Min(value = 0, message = "O valor minimo do perfil é 0")
    @Max(value = 3, message = "O valor máximo do perfil é 3")
    Integer perfilUsuario
) {
    
}
