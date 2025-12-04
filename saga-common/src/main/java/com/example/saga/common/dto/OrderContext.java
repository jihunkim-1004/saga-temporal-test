package com.example.saga.common.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 주문 처리에 필요한 컨텍스트 정보
 */
public class OrderContext {

    private String orderId;
    private String userId;
    private List<OrderItem> items;
    private BigDecimal totalAmount;

    public OrderContext() {
    }

    public OrderContext(String orderId, String userId, List<OrderItem> items, BigDecimal totalAmount) {
        this.orderId = orderId;
        this.userId = userId;
        this.items = items;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        return String.format("OrderContext{orderId='%s', userId='%s', items=%d, totalAmount=%s}",
                orderId, userId, items != null ? items.size() : 0, totalAmount);
    }
}

