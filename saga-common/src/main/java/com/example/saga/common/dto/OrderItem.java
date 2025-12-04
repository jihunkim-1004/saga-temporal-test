package com.example.saga.common.dto;

import java.math.BigDecimal;

/**
 * 주문 상품 정보
 */
public class OrderItem {

    private String itemId;
    private String itemName;
    private int quantity;
    private BigDecimal price;

    public OrderItem() {
    }

    public OrderItem(String itemId, String itemName, int quantity, BigDecimal price) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.price = price;
    }

    // Getters and Setters
    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return String.format("OrderItem{itemId='%s', name='%s', qty=%d, price=%s}",
                itemId, itemName, quantity, price);
    }
}

