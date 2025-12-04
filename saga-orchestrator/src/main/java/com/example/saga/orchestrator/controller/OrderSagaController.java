package com.example.saga.orchestrator.controller;

import com.example.saga.common.dto.OrderContext;
import com.example.saga.common.dto.OrderItem;
import com.example.saga.orchestrator.controller.dto.OrderRequest;
import com.example.saga.orchestrator.controller.dto.OrderResponse;
import com.example.saga.orchestrator.service.OrderSagaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 주문 Saga API 컨트롤러 (MSA 버전)
 * 
 * Orchestrator는 Workflow만 시작하고,
 * 실제 Activity는 각 서비스의 Worker가 처리합니다.
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Order Saga", description = "주문 처리 Saga API (MSA)")
public class OrderSagaController {

    private static final Logger log = LoggerFactory.getLogger(OrderSagaController.class);

    private final OrderSagaService orderSagaService;

    public OrderSagaController(OrderSagaService orderSagaService) {
        this.orderSagaService = orderSagaService;
    }

    @PostMapping
    @Operation(summary = "주문 생성", 
               description = "새로운 주문을 생성합니다. Workflow가 각 서비스(Order→Payment→Inventory)를 순차 호출합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "주문 성공",
                    content = @Content(schema = @Schema(implementation = OrderResponse.class))),
            @ApiResponse(responseCode = "500", description = "주문 실패 (보상 트랜잭션 실행됨)")
    })
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest request) {
        String orderId = "ORDER-" + UUID.randomUUID().toString().substring(0, 8);

        log.info("📦 주문 요청: orderId={}, userId={}", orderId, request.getUserId());

        try {
            OrderContext context = new OrderContext(
                    orderId,
                    request.getUserId(),
                    request.getItems().stream()
                            .map(item -> new OrderItem(
                                    item.getItemId(),
                                    item.getItemName(),
                                    item.getQuantity(),
                                    item.getPrice()))
                            .collect(Collectors.toList()),
                    request.calculateTotalAmount()
            );

            String result = orderSagaService.processOrder(context);

            return ResponseEntity.ok(OrderResponse.success(
                    orderId,
                    result,
                    request.calculateTotalAmount()
            ));

        } catch (Exception e) {
            log.error("❌ 주문 실패: {}", getRootCauseMessage(e));
            return ResponseEntity.internalServerError()
                    .body(OrderResponse.failure(orderId, getRootCauseMessage(e)));
        }
    }

    @PostMapping("/test/sample")
    @Operation(summary = "🧪 샘플 주문 테스트", 
               description = "샘플 데이터로 주문을 테스트합니다. 결과는 각 서비스의 설정에 따라 달라집니다.")
    public ResponseEntity<OrderResponse> testSampleOrder() {
        return createOrder(createSampleRequest());
    }

    @GetMapping("/health")
    @Operation(summary = "헬스 체크", description = "Orchestrator 상태를 확인합니다.")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Orchestrator is running. Make sure all services are running!");
    }

    /**
     * 샘플 주문 요청
     */
    private OrderRequest createSampleRequest() {
        OrderRequest request = new OrderRequest();
        request.setUserId("USER-001");
        request.setItems(Arrays.asList(
                new OrderRequest.OrderItemRequest("ITEM-001", "노트북", 2, new BigDecimal("1500000")),
                new OrderRequest.OrderItemRequest("ITEM-002", "마우스", 1, new BigDecimal("50000"))
        ));
        return request;
    }

    private String getRootCauseMessage(Throwable e) {
        Throwable cause = e;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getMessage();
    }
}
