package com.bolto.bolto.services.interfaces;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.bolto.bolto.domain.planosContas.PlanoConta;
import com.bolto.bolto.domain.planosContas.RequestPlanoContaDTO;
import com.bolto.bolto.domain.planosContas.ResponsePlanoContaDTO;

import lombok.NonNull;

public interface IPlanoContaServices {
    PlanoConta buscarPlanoContaPorId(@NonNull Long id);

    List<ResponsePlanoContaDTO> buscarPlanosContas(Pageable pageable);

    ResponsePlanoContaDTO cadastrarPlanoConta(RequestPlanoContaDTO dto);

    void atualizarPlanoConta(Long id, RequestPlanoContaDTO dto);

    void deletarPlanoConta(Long id);
}
