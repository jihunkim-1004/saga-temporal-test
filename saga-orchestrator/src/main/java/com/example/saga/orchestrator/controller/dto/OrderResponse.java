package com.example.saga.orchestrator.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 주문 응답 DTO
 */
@Schema(description = "주문 응답")
public class OrderResponse {

    @Schema(description = "성공 여부")
    private boolean success;

    @Schema(description = "주문 ID", example = "ORDER-abc12345")
    private String orderId;

    @Schema(description = "메시지", example = "주문 처리 완료")
    private String message;

    @Schema(description = "총 금액", example = "3050000")
    private BigDecimal totalAmount;

    @Schema(description = "처리 시간")
    private LocalDateTime processedAt;

    @Schema(description = "에러 메시지 (실패 시)")
    private String errorMessage;

    public OrderResponse() {
        this.processedAt = LocalDateTime.now();
    }

    public static OrderResponse success(String orderId, String message, BigDecimal totalAmount) {
        OrderResponse response = new OrderResponse();
        response.success = true;
        response.orderId = orderId;
        response.message = message;
        response.totalAmount = totalAmount;
        return response;
    }

    public static OrderResponse failure(String orderId, String errorMessage) {
        OrderResponse response = new OrderResponse();
        response.success = false;
        response.orderId = orderId;
        response.message = "주문 처리 실패";
        response.errorMessage = errorMessage;
        return response;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}

