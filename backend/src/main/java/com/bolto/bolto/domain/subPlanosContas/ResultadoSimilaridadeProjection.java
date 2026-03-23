package com.bolto.bolto.domain.subPlanosContas;

public interface ResultadoSimilaridadeProjection {
    Long getId();
    String getCodigo();
    String getDescricao();
    String getDescricaoSemantica();
    
    float getDistancia();
}