package com.example.saga.orchestrator.service;

import com.example.saga.common.dto.OrderContext;
import com.example.saga.orchestrator.config.TemporalConfig;
import com.example.saga.orchestrator.workflow.OrderSagaWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 주문 Saga 서비스 (MSA 버전)
 * 
 * Temporal Workflow를 시작하여 분산 트랜잭션을 처리합니다.
 * Activity는 각 서비스의 Worker가 처리합니다.
 */
@Service
public class OrderSagaService {

    private static final Logger log = LoggerFactory.getLogger(OrderSagaService.class);

    private final WorkflowClient workflowClient;

    public OrderSagaService(WorkflowClient workflowClient) {
        this.workflowClient = workflowClient;
    }

    /**
     * 주문 처리 Workflow 실행
     */
    public String processOrder(OrderContext context) {
        log.info("📦 주문 Workflow 시작: {}", context);

        WorkflowOptions options = WorkflowOptions.newBuilder()
                .setTaskQueue(TemporalConfig.ORCHESTRATOR_TASK_QUEUE)
                .setWorkflowId("order-saga-" + context.getOrderId())
                .build();

        OrderSagaWorkflow workflow = workflowClient.newWorkflowStub(
                OrderSagaWorkflow.class, options);

        return workflow.processOrder(context);
    }
}
