package com.bolto.bolto.services.interfaces;

import java.time.LocalDateTime;
import java.util.List;

import com.bolto.bolto.domain.carteira.Carteira;
import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.transacaoCredito.TransacaoCredito;

public interface ITransacaoCreditoServices {
    TransacaoCredito buscarTransacaoCreditoPorId(Long id);

    TransacaoCredito registrarConsumo(Carteira carteira, Integer valor, Documento doc, String referencia);

    TransacaoCredito registrarEstorno(Carteira carteira, TransacaoCredito transacaoOriginal, String motivo);

    TransacaoCredito registrarCompra(Carteira carteira, Integer valor);

    TransacaoCredito registrarBonus(Carteira carteira, Integer valor);

    List<TransacaoCredito> buscarTransacoesPendentesAntigas(LocalDateTime limite);

    void concluirTransacao(Long id);
}
