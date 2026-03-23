package com.bolto.bolto.controllers;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bolto.bolto.domain.planosContas.RequestPlanoContaDTO;
import com.bolto.bolto.domain.planosContas.ResponsePlanoContaDTO;
import com.bolto.bolto.services.PlanoContaServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/planoConta")
@RequiredArgsConstructor
public class PlanoContaController {
    private final PlanoContaServices planoContaServices;

    @GetMapping("/")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<ResponsePlanoContaDTO>> buscarPlanosContas(Pageable pageable){
        List<ResponsePlanoContaDTO> planosContas = this.planoContaServices.buscarPlanosContas(pageable);
        return ResponseEntity.ok().body(planosContas);
    }

    @PostMapping("/")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ResponsePlanoContaDTO> cadastrarPlanoConta(@Valid @RequestBody RequestPlanoContaDTO dto){
        ResponsePlanoContaDTO planoContaCriado = this.planoContaServices.cadastrarPlanoConta(dto);
        return ResponseEntity.ok().body(planoContaCriado);
    }
}
