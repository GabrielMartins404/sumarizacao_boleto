package com.bolto.bolto.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bolto.bolto.domain.subPlanosContas.ResultadoSimilaridadeProjection;
import com.bolto.bolto.domain.subPlanosContas.SubPlanoConta;

import io.lettuce.core.dynamic.annotation.Param;

@Repository
public interface SubPlanoContaRepository extends JpaRepository<SubPlanoConta, Long> {
    @Query(value = """
        SELECT 
            s.id, 
            s.codigo, 
            s.descricao, 
            s.descricao_semantica AS descricaoSemantica,
            (s.embedding <=> cast(:vetorBusca as vector)) as distancia 
        FROM sub_plano_contas s
        ORDER BY distancia ASC
        LIMIT 5
    """, nativeQuery = true)
    List<ResultadoSimilaridadeProjection> buscarPorSimilaridade(@Param("vetorBusca") float[] vetorBusca);
}
