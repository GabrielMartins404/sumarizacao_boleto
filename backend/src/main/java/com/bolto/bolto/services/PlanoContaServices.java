package com.bolto.bolto.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bolto.bolto.domain.planosContas.PlanoConta;
import com.bolto.bolto.domain.planosContas.RequestPlanoContaDTO;
import com.bolto.bolto.domain.planosContas.ResponsePlanoContaDTO;
import com.bolto.bolto.repositories.PlanoContaRepository;
import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.bolto.bolto.services.interfaces.IPlanoContaServices;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlanoContaServices implements IPlanoContaServices {
    private final PlanoContaRepository planoContaRepository;

    @Override
    @Transactional(readOnly = true)
    public PlanoConta buscarPlanoContaPorId(@NonNull Long id) {
        Optional<PlanoConta> planoConta = this.planoContaRepository.findById(id);
        return planoConta
                .orElseThrow(
                        () -> new ResourceNotFoundException("O Plano Conta com id: " + id + " não foi localizado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResponsePlanoContaDTO> buscarPlanosContas(Pageable pageable) {
        List<PlanoConta> planoContas = this.planoContaRepository.findAll(pageable).getContent();
        return planoContas.stream().map(ResponsePlanoContaDTO::fromEntity).toList();
    }

    @Override
    @Transactional
    public ResponsePlanoContaDTO cadastrarPlanoConta(RequestPlanoContaDTO dto) {
        PlanoConta planoConta = new PlanoConta();
        planoConta.configurarCadastroPlanoConta(dto);
        this.planoContaRepository.save(planoConta);
        return ResponsePlanoContaDTO.fromEntity(planoConta);
    }

    @Override
    @Transactional
    public void atualizarPlanoConta(Long id, RequestPlanoContaDTO dto) {
        PlanoConta planoConta = this.buscarPlanoContaPorId(id);
        planoConta.configurarCadastroPlanoConta(dto);
        this.planoContaRepository.save(planoConta);
    }

    @Override
    @Transactional
    public void deletarPlanoConta(Long id) {
        PlanoConta planoConta = this.buscarPlanoContaPorId(id);
        this.planoContaRepository.delete(planoConta);
    }
}
