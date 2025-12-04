package com.example.saga.orchestrator.workflow;

import com.example.saga.common.dto.OrderContext;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/**
 * 주문 Saga Workflow 인터페이스
 * 
 * Temporal Workflow는 분산 트랜잭션의 오케스트레이터 역할을 합니다.
 * 실패 시 자동으로 보상 트랜잭션(Saga 패턴)을 실행합니다.
 */
@WorkflowInterface
public interface OrderSagaWorkflow {

    /**
     * 주문 처리 워크플로우 실행
     * 
     * @param context 주문 컨텍스트
     * @return 처리 결과 메시지
     */
    @WorkflowMethod
    String processOrder(OrderContext context);
}

