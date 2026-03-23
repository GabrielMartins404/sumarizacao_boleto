package com.bolto.bolto.services;


import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CarteiraGratuitaServices {

    private final RedisTemplate<String, String> redisTemplate;

    // Constante: 30 dias em segundos
    private static final long PERIODO_MENSAL = 30L * 24 * 60 * 60;
   
    //Código responsável pelo gerenciamento dos créditos gratuitos
    public boolean consumirCreditoGratuito(String deviceId, String ipAddress) {
        // Chave composta para segurança: "free:ip_do_cliente:id_do_device"
        String key = "free_usage:" + ipAddress + ":" + deviceId;

        // Incrementa o contador
        Long usoAtual = redisTemplate.opsForValue().increment(key);

        // Se for o primeiro acesso (usoAtual == 1), define a expiração para 30 dias
        if (usoAtual == 1) {
            redisTemplate.expire(key, PERIODO_MENSAL, TimeUnit.SECONDS);
        }

        // Verifica se passou do limite (ex: 5)
        return usoAtual <= 5;
    }
    
    public Long getCreditosRestantes(String deviceId, String ipAddress) {
         String key = "free_usage:" + ipAddress + ":" + deviceId;
         String valor = redisTemplate.opsForValue().get(key);
         long usados = valor == null ? 0 : Long.parseLong(valor);
         return Math.max(0, 5 - usados);
    }
}
