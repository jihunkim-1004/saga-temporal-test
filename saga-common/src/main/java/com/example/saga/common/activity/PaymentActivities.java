package com.example.saga.common.activity;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

import java.math.BigDecimal;

/**
 * 결제 서비스 Activity 인터페이스
 */
@ActivityInterface
public interface PaymentActivities {

    /**
     * 결제 처리
     */
    @ActivityMethod
    String processPayment(String orderId, BigDecimal amount) throws InterruptedException;

    /**
     * 환불 처리 (보상 트랜잭션)
     */
    @ActivityMethod
    void refundPayment(String orderId);
}

