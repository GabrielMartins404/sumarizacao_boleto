package com.bolto.bolto.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "emailExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2); // Mantém 2 threads sempre vivas
        executor.setMaxPoolSize(5);  // Sobe até 5 se estiver muito cheio
        executor.setQueueCapacity(500); // Fila de espera
        executor.setThreadNamePrefix("EmailThread-");
        executor.initialize();
        return executor;
    }
}