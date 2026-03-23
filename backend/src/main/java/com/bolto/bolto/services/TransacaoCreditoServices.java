package com.bolto.bolto.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bolto.bolto.domain.carteira.Carteira;
import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.transacaoCredito.StatusTransacao;
import com.bolto.bolto.domain.transacaoCredito.TipoTransacao;
import com.bolto.bolto.domain.transacaoCredito.TransacaoCredito;
import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.repositories.TransacaoCreditoRepository;
import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.bolto.bolto.services.interfaces.ITransacaoCreditoServices;
import com.bolto.bolto.services.interfaces.IUsuarioServices;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransacaoCreditoServices implements ITransacaoCreditoServices {
    private final TransacaoCreditoRepository transacaoCreditoRepository;
    private final IUsuarioServices usuarioServices;

    @Transactional(readOnly = true)
    public TransacaoCredito buscarTransacaoCreditoPorId(@NonNull Long id) {
        Optional<TransacaoCredito> transacaoCredito = this.transacaoCreditoRepository.findById(id);
        return transacaoCredito
                .orElseThrow(() -> new ResourceNotFoundException(
                        "A Transação de Crédito com id: " + id + " não foi localizada"));
    }

    @Transactional(readOnly = true)
    public List<TransacaoCredito> buscarTransacaoCreditoDoUsuario(Pageable pageable) {
        Usuario usuario = this.usuarioServices.buscarUsuarioLogado();
        return this.transacaoCreditoRepository.findByCarteira(usuario.getCarteira());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransacaoCredito> buscarTransacoesPendentesAntigas(LocalDateTime limite) {
        return this.transacaoCreditoRepository.findByStatusTransacaoAndDataHoraBefore(StatusTransacao.PENDENTE, limite);
    }

    @Override
    @Transactional
    public TransacaoCredito registrarConsumo(Carteira carteira, Integer valor, Documento doc, String referencia) {
        TransacaoCredito transacaoCredito = new TransacaoCredito();
        transacaoCredito.registrar(carteira, valor, TipoTransacao.CONSUMO, "Consumo de créditos :" + doc.getId(),
                StatusTransacao.PENDENTE, referencia, doc);
        return this.transacaoCreditoRepository.save(transacaoCredito);
    }

    @Override
    @Transactional
    public TransacaoCredito registrarEstorno(Carteira carteira, TransacaoCredito transacaoOriginal, String motivo) {
        TransacaoCredito transacaoCredito = new TransacaoCredito();
        transacaoCredito.estornar(carteira, transacaoOriginal, motivo);
        return this.transacaoCreditoRepository.save(transacaoCredito);
    }

    @Override
    @Transactional
    public TransacaoCredito registrarCompra(Carteira carteira, Integer valor) {
        TransacaoCredito transacaoCredito = new TransacaoCredito();
        transacaoCredito.registrar(carteira, valor, TipoTransacao.COMPRA, "Compra de créditos",
                StatusTransacao.CONCLUIDO, null, null);
        return this.transacaoCreditoRepository.save(transacaoCredito);
    }

    @Override
    @Transactional
    public TransacaoCredito registrarBonus(Carteira carteira, Integer valor) {
        TransacaoCredito transacaoCredito = new TransacaoCredito();
        transacaoCredito.registrar(carteira, valor, TipoTransacao.BONUS, "Bonus de créditos", StatusTransacao.CONCLUIDO,
                null, null);
        return this.transacaoCreditoRepository.save(transacaoCredito);
    }

    @Override
    @Transactional
    public void concluirTransacao(Long id) {
        TransacaoCredito transacaoCredito = this.buscarTransacaoCreditoPorId(id);
        transacaoCredito.setStatusTransacao(StatusTransacao.CONCLUIDO);
        this.transacaoCreditoRepository.save(transacaoCredito);
    }

}
