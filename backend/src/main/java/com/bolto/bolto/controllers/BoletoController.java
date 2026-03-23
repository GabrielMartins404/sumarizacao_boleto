package com.bolto.bolto.controllers;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bolto.bolto.domain.boleto.ResponseBoletoDTO;
import com.bolto.bolto.services.BoletoServices;

import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/boleto")
@RequiredArgsConstructor
public class BoletoController {
    private final BoletoServices boletoServices;

    @GetMapping("/")
    public ResponseEntity<List<ResponseBoletoDTO>> listarBoletos(
            @PageableDefault(page = 0, size = 10, sort = "dataVencimento") Pageable pageable) {
        List<ResponseBoletoDTO> boletos = boletoServices.buscarBoletosPorUsuario(pageable);
        return ResponseEntity.ok().body(boletos);
    }
}
