package com.bolto.bolto.jobs;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.bolto.bolto.domain.transacaoCredito.TransacaoCredito;
import com.bolto.bolto.services.interfaces.ICarteiraServices;
import com.bolto.bolto.services.interfaces.ITransacaoCreditoServices;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MonitoramentoTransacoesJob {
    private final ITransacaoCreditoServices transacaoServices;
    private final ICarteiraServices carteiraServices;

    @Scheduled(fixedRate = 600000) // Roda a cada 10 min
    public void cancelarTransacoesPresas() {
        System.out.println("Analisando transações inconsistentes");
        LocalDateTime limite = LocalDateTime.now().minusMinutes(10);

        List<TransacaoCredito> presas = this.transacaoServices.buscarTransacoesPendentesAntigas(limite);

        for (TransacaoCredito t : presas) {
            this.carteiraServices.realizarEstorno(t.getId(), "Timeout: Worker não respondeu a tempo.");
        }
    }
}
