package com.bolto.bolto.domain.documento;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record RequestRenomearDocumentoDTO(
                @NotBlank(message = "O padrão desejado de renomeação é obrigatório") String template,

                @NotEmpty(message = "A lista de IDs de documentos é obrigatória") @Size(min = 1, message = "A lista de documentos deve conter pelo menos 1") List<UUID> ids) {

}
