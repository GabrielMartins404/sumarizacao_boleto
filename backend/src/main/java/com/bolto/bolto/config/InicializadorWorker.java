package com.bolto.bolto.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.bolto.bolto.services.RedisWorkerService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InicializadorWorker implements CommandLineRunner {

    private final RedisWorkerService workerService;

    @Override
    public void run(String... args) {
        // Dispara os métodos assíncronos. 
        // Como eles têm @Async, o Java cria threads novas e solta a principal.
        workerService.vigiarFilaSucesso();
        workerService.vigiarFilaErro();
    }
}