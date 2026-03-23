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

import com.bolto.bolto.domain.subPlanosContas.RequestSubPlanoContaDTO;
import com.bolto.bolto.domain.subPlanosContas.ResponseSubPlanoContaDTO;
import com.bolto.bolto.services.SubPlanoContaServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/subPlanoConta")
@RequiredArgsConstructor
public class SubPlanoContaController {
    private final SubPlanoContaServices subPlanoContaServices;

    @GetMapping("/")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<ResponseSubPlanoContaDTO>> buscarPlanosContas(Pageable pageable){
        List<ResponseSubPlanoContaDTO> subPlanosContas = this.subPlanoContaServices.buscarSubPlanosContas(pageable);
        return ResponseEntity.ok().body(subPlanosContas);
    }

    @PostMapping("/")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ResponseSubPlanoContaDTO> cadastrarSubPlano(@Valid @RequestBody RequestSubPlanoContaDTO dto){
        ResponseSubPlanoContaDTO subPlanoContaCriado = this.subPlanoContaServices.cadastrarSubPlanoConta(dto);
        return ResponseEntity.ok().body(subPlanoContaCriado);
    }
}
