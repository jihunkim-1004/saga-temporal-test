package com.example.saga.order;

import com.example.saga.common.SagaStep;
import com.example.saga.common.StepResult;
import com.example.saga.common.dto.OrderContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 주문 서비스 Saga Step
 * 주문 생성 및 취소를 담당합니다.
 */
@Component
public class OrderSagaStep implements SagaStep<OrderContext> {

    private static final Logger log = LoggerFactory.getLogger(OrderSagaStep.class);
    private static final String SERVICE_NAME = "OrderService";

    // 메모리 기반 주문 저장소 (실제로는 DB 사용)
    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    @Override
    public String getName() {
        return SERVICE_NAME;
    }

    @Override
    public StepResult execute(OrderContext context) {
        try {
            String orderId = context.getOrderId();

            // 주문 생성
            Order order = new Order(
                    orderId,
                    context.getUserId(),
                    context.getItems(),
                    context.getTotalAmount(),
                    OrderStatus.CREATED
            );

            orders.put(orderId, order);

            log.info("✅ [{}] 주문 생성 완료: {}", SERVICE_NAME, orderId);

            return StepResult.success(SERVICE_NAME, Map.of("order", order));

        } catch (Exception e) {
            log.error("❌ [{}] 주문 생성 실패: {}", SERVICE_NAME, e.getMessage());
            return StepResult.failure(SERVICE_NAME, e.getMessage());
        }
    }

    @Override
    public StepResult compensate(OrderContext context) {
        try {
            String orderId = context.getOrderId();

            Order order = orders.get(orderId);
            if (order != null) {
                order.setStatus(OrderStatus.CANCELLED);
                log.info("🔄 [{}] 주문 취소 완료: {}", SERVICE_NAME, orderId);
            }

            return StepResult.success(SERVICE_NAME, Map.of("cancelledOrderId", orderId));

        } catch (Exception e) {
            log.error("❌ [{}] 주문 취소 실패: {}", SERVICE_NAME, e.getMessage());
            return StepResult.failure(SERVICE_NAME, e.getMessage());
        }
    }

    /**
     * 주문 조회 (테스트용)
     */
    public Order getOrder(String orderId) {
        return orders.get(orderId);
    }
}

