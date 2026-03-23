package com.bolto.bolto.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bolto.bolto.domain.carteira.RequestAtualizaCarteiraDTO;
import com.bolto.bolto.services.CarteiraServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/carteira")
@RequiredArgsConstructor
public class CarteiraController {
    private final CarteiraServices carteiraServices;

    // @GetMapping("/")
    // public ResponseEntity<List<ResponseBoletoDTO>> listarBoletos(
    //         @PageableDefault(page = 0, size = 10, sort = "dataVencimento") Pageable pageable) {
    //     List<ResponseBoletoDTO> boletos = boletoServices.buscarBoletosPorUsuario(pageable);
    //     return ResponseEntity.ok().body(boletos);
    // }

    @PostMapping("/adicionar")
    public ResponseEntity<Void> adicionarCredito(@Valid @RequestBody RequestAtualizaCarteiraDTO dto) {
        this.carteiraServices.adicionarCompra(dto);
        return ResponseEntity.ok().build();
    }

    // @PostMapping("/renomear")
    // public ResponseEntity<Void> aplicarNomesPersonalizados(@Valid @RequestBody RequestRenomearBoletoDTO dto) {
    //     this.boletoServices.aplicarNomesPersonalizados(dto);
    //     return ResponseEntity.ok().build();
    // }

    // @PostMapping("/download")
    // public ResponseEntity<?> downloadZip(@RequestBody List<Long> ids, HttpServletResponse response) {
        
    //    if (ids.size() == 1) {
    //         String url = boletoServices.downloadUnitario(ids.get(0));
            
    //         // Retorna JSON para o front abrir a janela
    //         return ResponseEntity.ok(Map.of("tipo", "URL", "url", url));
        
    //     } else {
    //         // Lógica ZIP
    //         boletoServices.downloadEmMassa(ids, response);
    //         return null; // O response já foi commited pelo ZipOutputStream
    //     }
    // }
}
