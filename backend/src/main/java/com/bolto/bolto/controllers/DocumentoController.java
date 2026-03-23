package com.bolto.bolto.controllers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bolto.bolto.domain.documento.RequestRenomearDocumentoDTO;
import com.bolto.bolto.domain.documento.RequestUploadDocumento;
import com.bolto.bolto.services.DocumentoServices;
import com.bolto.bolto.services.DownloadServices;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/documento")
@RequiredArgsConstructor
public class DocumentoController {
    private final DocumentoServices documentoServices;
    private final DownloadServices downloadServices;

    @PostMapping("/upload")
    public ResponseEntity<Void> uploadDocumento(@Valid @ModelAttribute RequestUploadDocumento dto) {
        this.documentoServices.uploadDocumento(dto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/renomear")
    public ResponseEntity<Void> aplicarNomesPersonalizados(@Valid @RequestBody RequestRenomearDocumentoDTO dto) {
        this.documentoServices.aplicarNomesPersonalizados(dto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/download")
    public ResponseEntity<?> downloadZip(@RequestBody List<UUID> ids, HttpServletResponse response) {

        if (ids.size() == 1) {
            String url = this.downloadServices.downloadUnitario(ids.get(0));

            // Retorna JSON para o front abrir a janela
            return ResponseEntity.ok(Map.of("tipo", "URL", "url", url));

        } else {
            // Lógica ZIP
            this.downloadServices.downloadEmMassa(ids, response);
            return null; // O response já foi commited pelo ZipOutputStream
        }
    }
}
