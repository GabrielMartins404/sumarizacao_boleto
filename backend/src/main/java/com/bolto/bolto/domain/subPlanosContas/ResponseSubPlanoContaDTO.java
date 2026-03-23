package com.bolto.bolto.domain.subPlanosContas;

public record ResponseSubPlanoContaDTO(
    Long id,
    String codigo,
    String descricao,
    Long planoContaId,
    String planoContaDescricao
) {
    public static ResponseSubPlanoContaDTO fromEntity(SubPlanoConta subPlanoConta){
        return new ResponseSubPlanoContaDTO(
            subPlanoConta.getId(),
            subPlanoConta.getCodigo(),
            subPlanoConta.getDescricao(),
            subPlanoConta.getPlanoConta().getId(),
            subPlanoConta.getPlanoConta().getDescricao()
        );
    }
} 
