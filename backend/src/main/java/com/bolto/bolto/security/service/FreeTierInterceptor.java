package com.bolto.bolto.security.service;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.bolto.bolto.services.CarteiraGratuitaServices;
import com.bolto.bolto.services.exceptions.BusinessRuleException;
import com.bolto.bolto.services.exceptions.PaymentRuleException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FreeTierInterceptor implements HandlerInterceptor {

    private final CarteiraGratuitaServices carteiraGratuitaServices;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // 1. Identificação
        String deviceId = request.getHeader("X-Device-Id");
        String ip = request.getRemoteAddr(); // Ou header X-Forwarded-For se usar proxy

        if (deviceId == null) {
            throw new BusinessRuleException("Device ID não encontrado");
        }

        // 2. Verificação
        boolean podeUsar = carteiraGratuitaServices.consumirCreditoGratuito(deviceId, ip);

        if (!podeUsar) {
            // 3. Bloqueio "Soft"
            throw new PaymentRuleException("Você usou seus 5 créditos gratuitos.");
        }

        // Adiciona header na resposta para o front saber quantos restam
        response.addHeader("X-Credits-Remaining",
                String.valueOf(carteiraGratuitaServices.getCreditosRestantes(deviceId, ip)));

        return true;
    }
}