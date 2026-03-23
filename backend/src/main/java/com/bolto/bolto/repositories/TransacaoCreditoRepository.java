package com.bolto.bolto.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bolto.bolto.domain.carteira.Carteira;
import com.bolto.bolto.domain.transacaoCredito.StatusTransacao;
import com.bolto.bolto.domain.transacaoCredito.TransacaoCredito;

@Repository
public interface TransacaoCreditoRepository extends JpaRepository<TransacaoCredito, Long> {
    List<TransacaoCredito> findByCarteira(Carteira carteira);
    List<TransacaoCredito> findByStatusTransacaoAndDataHoraBefore(StatusTransacao status, LocalDateTime limite);
}
