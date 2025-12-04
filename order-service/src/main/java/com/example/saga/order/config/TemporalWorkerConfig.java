package com.example.saga.order.config;

import com.example.saga.order.OrderActivitiesImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Order Service Temporal Worker 설정
 */
@Configuration
public class TemporalWorkerConfig {

    private static final Logger log = LoggerFactory.getLogger(TemporalWorkerConfig.class);

    public static final String TASK_QUEUE = "ORDER_TASK_QUEUE";

    @Value("${temporal.server.address:localhost:7233}")
    private String temporalServerAddress;

    private WorkflowServiceStubs service;
    private WorkerFactory factory;

    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {
        log.info("🔌 [OrderService] Temporal Server 연결: {}", temporalServerAddress);
        service = WorkflowServiceStubs.newLocalServiceStubs();
        return service;
    }

    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs service) {
        return WorkflowClient.newInstance(service);
    }

    @Bean
    public WorkerFactory workerFactory(WorkflowClient client, OrderActivitiesImpl orderActivities) {
        log.info("🚀 [OrderService] Temporal Worker 시작...");

        factory = WorkerFactory.newInstance(client);

        Worker worker = factory.newWorker(TASK_QUEUE);

        // Activity 등록
        worker.registerActivitiesImplementations(orderActivities);

        factory.start();

        log.info("✅ [OrderService] Worker 시작 완료 (Task Queue: {})", TASK_QUEUE);

        return factory;
    }

    @PreDestroy
    public void shutdown() {
        log.info("🛑 [OrderService] Worker 종료...");
        if (factory != null) factory.shutdown();
        if (service != null) service.shutdown();
    }
}

