package com.example.saga.orchestrator.workflow;

import com.example.saga.common.activity.InventoryActivities;
import com.example.saga.common.activity.OrderActivities;
import com.example.saga.common.activity.PaymentActivities;
import com.example.saga.common.dto.OrderContext;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.failure.ActivityFailure;
import io.temporal.workflow.Saga;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.time.Duration;

/**
 * 주문 Saga Workflow 구현체 (MSA 버전)
 * 
 * 각 Activity는 서로 다른 Task Queue로 전송되어
 * 독립적인 서비스의 Worker가 처리합니다.
 * 
 * 실행 순서:
 * 1. 주문 생성 → ORDER_TASK_QUEUE (Order Service)
 * 2. 결제 처리 → PAYMENT_TASK_QUEUE (Payment Service)
 * 3. 재고 차감 → INVENTORY_TASK_QUEUE (Inventory Service)
 */
public class OrderSagaWorkflowImpl implements OrderSagaWorkflow {

    private static final Logger log = Workflow.getLogger(OrderSagaWorkflowImpl.class);

    // 각 서비스의 Task Queue
    private static final String ORDER_TASK_QUEUE = "ORDER_TASK_QUEUE";
    private static final String PAYMENT_TASK_QUEUE = "PAYMENT_TASK_QUEUE";
    private static final String INVENTORY_TASK_QUEUE = "INVENTORY_TASK_QUEUE";

    // 공통 Activity 옵션
    private ActivityOptions createActivityOptions(String taskQueue) {
        return ActivityOptions.newBuilder()
                .setTaskQueue(taskQueue)  // 각 서비스의 Task Queue 지정!
                .setStartToCloseTimeout(Duration.ofSeconds(30))
                .setRetryOptions(RetryOptions.newBuilder()
                        .setMaximumAttempts(3)
                        .setInitialInterval(Duration.ofSeconds(1))
                        .setBackoffCoefficient(2.0)
                        .build())
                .build();
    }

    // 각 서비스의 Activity Stub (서로 다른 Task Queue)
    private final OrderActivities orderActivities = 
            Workflow.newActivityStub(OrderActivities.class, createActivityOptions(ORDER_TASK_QUEUE));
    
    private final PaymentActivities paymentActivities = 
            Workflow.newActivityStub(PaymentActivities.class, createActivityOptions(PAYMENT_TASK_QUEUE));
    
    private final InventoryActivities inventoryActivities = 
            Workflow.newActivityStub(InventoryActivities.class, createActivityOptions(INVENTORY_TASK_QUEUE));

    @Override
    public String processOrder(OrderContext context) {
        log.info("========================================");
        log.info("🚀 [Orchestrator] Saga Workflow 시작: {}", context.getOrderId());
        log.info("========================================");

        // Saga 설정 - 병렬 보상 비활성화 (순차적 롤백)
        Saga.Options sagaOptions = new Saga.Options.Builder()
                .setParallelCompensation(false)
                .setContinueWithError(false)
                .build();
        
        Saga saga = new Saga(sagaOptions);

        try {
            // Step 1: 주문 생성 (→ Order Service)
            log.info("▶️ Step 1/3: 주문 생성 중... (→ ORDER_TASK_QUEUE)");
            String orderId = orderActivities.createOrder(context);
            saga.addCompensation(orderActivities::cancelOrder, orderId);
            log.info("✓ Step 1/3: 주문 생성 완료 (Order Service)");

            // Step 2: 결제 처리 (→ Payment Service)
            log.info("▶️ Step 2/3: 결제 처리 중... (→ PAYMENT_TASK_QUEUE)");
            String paymentId = paymentActivities.processPayment(orderId, context.getTotalAmount());
            saga.addCompensation(paymentActivities::refundPayment, orderId);
            log.info("✓ Step 2/3: 결제 완료 (Payment Service)");

            // Step 3: 재고 차감 (→ Inventory Service)
            log.info("▶️ Step 3/3: 재고 차감 중... (→ INVENTORY_TASK_QUEUE)");
            inventoryActivities.reserveInventory(orderId, context.getItems());
            saga.addCompensation(inventoryActivities::releaseInventory, orderId);
            log.info("✓ Step 3/3: 재고 차감 완료 (Inventory Service)");

            log.info("========================================");
            log.info("✅ [Orchestrator] Saga Workflow 성공!");
            log.info("========================================");

            return "주문 처리 완료: " + orderId;

        } catch (ActivityFailure e) {
            log.error("💥 [Orchestrator] Workflow 실패: {}", e.getMessage());
            log.info("----------------------------------------");
            log.info("🔄 [Orchestrator] 보상 트랜잭션 시작 (롤백)");
            log.info("----------------------------------------");
            
            saga.compensate();
            
            log.info("----------------------------------------");
            log.info("🔄 [Orchestrator] 보상 트랜잭션 완료");
            log.info("----------------------------------------");

            throw e;
        }
    }
}
