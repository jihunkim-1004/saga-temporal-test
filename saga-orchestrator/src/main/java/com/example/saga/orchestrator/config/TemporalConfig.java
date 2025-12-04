package com.example.saga.orchestrator.config;

import com.example.saga.orchestrator.workflow.OrderSagaWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Orchestrator Temporal 설정 (MSA 버전)
 * 
 * Orchestrator는 Workflow만 등록합니다.
 * Activity는 각 서비스의 Worker가 처리합니다.
 */
@Configuration
public class TemporalConfig {

    private static final Logger log = LoggerFactory.getLogger(TemporalConfig.class);

    // Orchestrator의 Task Queue (Workflow용)
    public static final String ORCHESTRATOR_TASK_QUEUE = "ORCHESTRATOR_TASK_QUEUE";

    private WorkflowServiceStubs service;
    private WorkerFactory factory;

    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {
        log.info("🔌 [Orchestrator] Temporal Server 연결...");
        service = WorkflowServiceStubs.newLocalServiceStubs();
        return service;
    }

    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs service) {
        return WorkflowClient.newInstance(service);
    }

    @Bean
    public WorkerFactory workerFactory(WorkflowClient client) {
        log.info("🚀 [Orchestrator] Temporal Worker 시작...");

        factory = WorkerFactory.newInstance(client);

        Worker worker = factory.newWorker(ORCHESTRATOR_TASK_QUEUE);

        // Workflow만 등록! (Activity는 각 서비스가 처리)
        worker.registerWorkflowImplementationTypes(OrderSagaWorkflowImpl.class);

        factory.start();

        log.info("✅ [Orchestrator] Worker 시작 완료 (Task Queue: {})", ORCHESTRATOR_TASK_QUEUE);
        log.info("📋 Activity는 각 서비스의 Worker가 처리합니다:");
        log.info("   - Order Service    → ORDER_TASK_QUEUE");
        log.info("   - Payment Service  → PAYMENT_TASK_QUEUE");
        log.info("   - Inventory Service → INVENTORY_TASK_QUEUE");

        return factory;
    }

    @PreDestroy
    public void shutdown() {
        log.info("🛑 [Orchestrator] Worker 종료...");
        if (factory != null) factory.shutdown();
        if (service != null) service.shutdown();
    }
}
