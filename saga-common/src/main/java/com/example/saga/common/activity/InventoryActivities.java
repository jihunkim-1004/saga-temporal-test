package com.example.saga.common.activity;

import com.example.saga.common.dto.OrderItem;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

import java.util.List;

/**
 * 재고 서비스 Activity 인터페이스
 */
@ActivityInterface
public interface InventoryActivities {

    /**
     * 재고 차감
     */
    @ActivityMethod
    void reserveInventory(String orderId, List<OrderItem> items);

    /**
     * 재고 복구 (보상 트랜잭션)
     */
    @ActivityMethod
    void releaseInventory(String orderId);
}

