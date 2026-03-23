package com.bolto.bolto.services.events.boletos;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.bolto.bolto.services.BoletoServices;
import com.bolto.bolto.services.events.boletos.records.VicularBoletoAComprovanteEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BoletosListener {

    private final BoletoServices boletoServices;

    @EventListener
    @Async
    public void handleVicularBoletoAComprovante(VicularBoletoAComprovanteEvent event) {
        this.boletoServices.vincularComprovanteABoleto(event.comprovanteId());
    }
}
