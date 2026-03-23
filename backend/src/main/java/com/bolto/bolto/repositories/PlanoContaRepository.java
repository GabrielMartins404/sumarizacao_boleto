package com.bolto.bolto.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bolto.bolto.domain.planosContas.PlanoConta;

@Repository
public interface PlanoContaRepository extends JpaRepository<PlanoConta, Long> {
    
}
