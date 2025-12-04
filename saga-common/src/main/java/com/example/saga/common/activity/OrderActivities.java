package com.example.saga.common.activity;

import com.example.saga.common.dto.OrderContext;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

/**
 * 주문 서비스 Activity 인터페이스
 * Temporal이 이 인터페이스를 통해 Activity를 호출합니다.
 */
@ActivityInterface
public interface OrderActivities {

    /**
     * 주문 생성
     */
    @ActivityMethod
    String createOrder(OrderContext context);

    /**
     * 주문 취소 (보상 트랜잭션)
     */
    @ActivityMethod
    void cancelOrder(String orderId);
}

