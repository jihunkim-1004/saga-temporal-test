package com.example.saga.orchestrator.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

/**
 * 주문 요청 DTO
 */
@Schema(description = "주문 요청")
public class OrderRequest {

    @Schema(description = "사용자 ID", example = "USER-001")
    private String userId;

    @Schema(description = "주문 상품 목록")
    private List<OrderItemRequest> items;

    public OrderRequest() {
    }

    public OrderRequest(String userId, List<OrderItemRequest> items) {
        this.userId = userId;
        this.items = items;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }

    /**
     * 총 금액 계산
     */
    public BigDecimal calculateTotalAmount() {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Schema(description = "주문 상품")
    public static class OrderItemRequest {

        @Schema(description = "상품 ID", example = "ITEM-001")
        private String itemId;

        @Schema(description = "상품명", example = "노트북")
        private String itemName;

        @Schema(description = "수량", example = "2")
        private int quantity;

        @Schema(description = "단가", example = "1500000")
        private BigDecimal price;

        public OrderItemRequest() {
        }

        public OrderItemRequest(String itemId, String itemName, int quantity, BigDecimal price) {
            this.itemId = itemId;
            this.itemName = itemName;
            this.quantity = quantity;
            this.price = price;
        }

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
    }
}

