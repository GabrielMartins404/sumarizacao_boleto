package com.bolto.bolto.domain.usuario;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestCadastroUsuarioDTO(
    Long id,

    @NotBlank(message = "O nome da pessoa cadastrada não pode ser nem vazio ou nulo")
    @Size(max = 255, message = "O nome da pessoa cadastrada não deve ultrapassar 255 caracteres")
    String nome,

    @NotBlank(message = "A matricula da pessoa cadastrada não pode ser nem vazia ou nula")
    @Size(max = 50, message = "A matricula da pessoa cadastrada não deve ultrapassar 50 caracteres")
    String matricula,

    Long cursoId,

    @Size(max = 255, message = "A senha do usuário não deve ultrapassar 255 caracteres")
    @NotBlank(message = "A senha do usuário não pode ser nem vazio ou nulo")
    String senha,

    @Size(max = 255, message = "O email da pessoa cadastrada não deve ultrapassar 255 caracteres")
    @NotBlank(message = "O email da pessoa cadastrada não pode ser nem vazio ou nulo")
    @Email(message = "O email da pessoa cadastrada precisa ser válido")
    String email

    
) {
    
}
