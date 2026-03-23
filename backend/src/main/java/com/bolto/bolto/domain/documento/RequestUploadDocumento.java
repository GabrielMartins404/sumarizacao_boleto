package com.bolto.bolto.domain.documento;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RequestUploadDocumento(
    @NotNull(message = "Documento é obrigatório")
    @Size(min = 1, message = "Deve conter pelo menos um documento")
    List<MultipartFile> documento
) {
    
}
