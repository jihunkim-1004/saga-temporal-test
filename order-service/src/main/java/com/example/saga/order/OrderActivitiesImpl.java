package com.example.saga.order;

import com.example.saga.common.activity.OrderActivities;
import com.example.saga.common.dto.OrderContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 주문 서비스 Activity 구현체
 */
@Component
public class OrderActivitiesImpl implements OrderActivities {

    private static final Logger log = LoggerFactory.getLogger(OrderActivitiesImpl.class);

    // 메모리 기반 주문 저장소 (실제로는 DB 사용)
    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    @Override
    public String createOrder(OrderContext context) {
        String orderId = context.getOrderId();

        Order order = new Order(
                orderId,
                context.getUserId(),
                context.getItems(),
                context.getTotalAmount(),
                OrderStatus.CREATED
        );

        orders.put(orderId, order);

        log.info("✅ [OrderService] 주문 생성 완료: {}", orderId);

        return orderId;
    }

    @Override
    public void cancelOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order != null) {
            order.setStatus(OrderStatus.CANCELLED);
            log.info("🔄 [OrderService] 주문 취소 완료: {}", orderId);
        }
    }

    /**
     * 주문 조회 (테스트용)
     */
    public Order getOrder(String orderId) {
        return orders.get(orderId);
    }
}

