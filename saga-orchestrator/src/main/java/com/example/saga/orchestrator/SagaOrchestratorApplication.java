package com.example.saga.orchestrator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Temporal.io 기반 Saga Orchestrator 메인 애플리케이션
 * 
 * 실행 전 Temporal Server가 실행 중이어야 합니다.
 * docker-compose up -d
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.example.saga.orchestrator",
        "com.example.saga.order",
        "com.example.saga.payment",
        "com.example.saga.inventory"
})
public class SagaOrchestratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SagaOrchestratorApplication.class, args);
    }
}

