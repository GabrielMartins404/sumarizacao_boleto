package com.bolto.bolto.services;

import com.bolto.bolto.domain.documento.ResponseIADadosDTO;
import com.bolto.bolto.domain.documento.ResponseIAErroDTO;
import com.bolto.bolto.services.interfaces.ICarteiraServices;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy; // Se usar Spring Boot 3+ (ou javax.annotation para Spring 2)
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisWorkerService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final DocumentoServices documentoServices;
    private final ICarteiraServices carteiraServices;

    // Usamos 'volatile' para garantir que as threads vejam a mudança dessa variável
    // imediatamente
    private volatile boolean ativo = true;

    // Quando o Spring for reiniciar ou desligar, ele chama esse método primeiro.
    @PreDestroy
    public void shutdown() {
        System.out.println("--- Encerrando Workers do Redis... ---");
        this.ativo = false; // Isso quebra o while(ativo)
    }

    @Async("redisTaskExecutor")
    public void vigiarFilaSucesso() {
        System.out.println("--- Iniciando vigia da fila de SUCESSO ---");

        while (ativo) {
            try {
                // Verificação extra antes de tentar conectar
                if (redisTemplate.getConnectionFactory().getConnection().isClosed()) {
                    System.out.println("Conexão Redis fechada, parando loop.");
                    break;
                }

                String json = redisTemplate.opsForList().rightPop("fila:sucesso", 5, TimeUnit.SECONDS);

                if (json != null && ativo) { // Checa 'ativo' de novo caso tenha mudado durante o wait
                    System.out.println("Mensagem de sucesso recebida: " + json);
                    ResponseIADadosDTO dto = objectMapper.readValue(json, ResponseIADadosDTO.class);

                    documentoServices.classificarEProcessar(dto);
                }
            } catch (Exception e) {
                // --- DETECÇÃO DO ERRO DE SHUTDOWN ---
                if (e.getMessage() != null && e.getMessage().contains("destroyed")) {
                    System.out.println("Factory destruída (Shutdown detectado). Parando Worker.");
                    this.ativo = false; // Força a parada
                    break; // Sai do loop imediatamente
                }

                // Se for erro de conexão genérico (Redis caiu), apenas loga e espera
                if (ativo) {
                    System.err.println("Erro no loop (tentando reconectar em 2s): " + e.getMessage());
                    esperar(2000);
                }
            }
        }
        System.out.println("--- Worker SUCESSO finalizado ---");
    }

    @Async("redisTaskExecutor")
    public void vigiarFilaErro() {
        System.out.println("--- Iniciando vigia da fila de ERRO ---");

        while (ativo) {
            try {
                String json = redisTemplate.opsForList().rightPop("fila:erro", 5, TimeUnit.SECONDS);

                if (json != null && ativo) {
                    System.out.println("Mensagem de erro recebida: " + json);
                    ResponseIAErroDTO dto = objectMapper.readValue(json, ResponseIAErroDTO.class);
                    this.carteiraServices.realizarEstorno(dto.transacaoId(), "Estorno de valor de crédito ");
                }
            } catch (Exception e) {
                // Mesma proteção aqui
                if (e.getMessage() != null && e.getMessage().contains("destroyed")) {
                    this.ativo = false;
                    break;
                }

                if (ativo) {
                    System.err.println("Erro no loop erro: " + e.getMessage());
                    esperar(2000);
                }
            }
        }
        System.out.println("--- Worker ERRO finalizado ---");
    }

    private void esperar(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}