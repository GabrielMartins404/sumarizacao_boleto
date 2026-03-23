package com.bolto.bolto.domain.planosContas;

public record ResponsePlanoContaDTO(
    Long id,
    String codigo,
    String descricao
) {
    public static ResponsePlanoContaDTO fromEntity(PlanoConta planoConta){
        return new ResponsePlanoContaDTO(
            planoConta.getId(),
            planoConta.getCodigo(),
            planoConta.getDescricao()
        );
    }
} 
