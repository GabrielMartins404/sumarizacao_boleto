package com.bolto.bolto.services.interfaces;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.bolto.bolto.domain.subPlanosContas.RequestSubPlanoContaDTO;
import com.bolto.bolto.domain.subPlanosContas.ResponseSubPlanoContaDTO;
import com.bolto.bolto.domain.subPlanosContas.SubPlanoConta;

import lombok.NonNull;

public interface ISubPlanoContaServices {
    SubPlanoConta buscarSubPlanoContaPorId(@NonNull Long id);

    List<ResponseSubPlanoContaDTO> buscarSubPlanosContas(Pageable pageable);

    SubPlanoConta buscarSubPlanoMaisSimilar(String descricaoBoleto);

    ResponseSubPlanoContaDTO cadastrarSubPlanoConta(RequestSubPlanoContaDTO dto);

    ResponseSubPlanoContaDTO atualizarSubPlanoConta(Long id, RequestSubPlanoContaDTO dto);

    void deletarSubPlanoConta(Long id);
}
