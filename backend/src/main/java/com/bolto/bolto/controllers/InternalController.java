package com.bolto.bolto.controllers;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/internal")
@RequiredArgsConstructor
public class InternalController {
    //private final BoletoServices boletoServices;

    // @PutMapping("/boleto/{id}")
    // public ResponseEntity<Void> atualizarBoleto(@PathVariable Long id,
    // @RequestBody ResponseIABoletoDTO dto){
    // boletoServices.atualizarBoleto(id, dto);
    // return ResponseEntity.ok().build();
    // }

    // // @PutMapping("/carteira/erroUpdate/{id}")
    // // public ResponseEntity<Void> erroUpdateBoleto(@PathVariable Long id){
    // // carteiraServices(id);
    // // return ResponseEntity.ok().build();
    // // }
    // }
}
