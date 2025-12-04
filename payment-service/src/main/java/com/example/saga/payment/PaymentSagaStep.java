package com.example.saga.payment;

import com.example.saga.common.SagaStep;
import com.example.saga.common.StepResult;
import com.example.saga.common.dto.OrderContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 결제 서비스 Saga Step
 * 결제 처리 및 환불을 담당합니다.
 */
@Component
public class PaymentSagaStep implements SagaStep<OrderContext> {

    private static final Logger log = LoggerFactory.getLogger(PaymentSagaStep.class);
    private static final String SERVICE_NAME = "PaymentService";

    // 메모리 기반 결제 저장소 (실제로는 DB 사용)
    private final Map<String, Payment> payments = new ConcurrentHashMap<>();

    // 테스트용 실패 시뮬레이션 플래그
    private boolean simulateFailure = false;

    @Override
    public String getName() {
        return SERVICE_NAME;
    }

    @Override
    public StepResult execute(OrderContext context) {
        try {
            String orderId = context.getOrderId();
            BigDecimal amount = context.getTotalAmount();

            // 실패 시뮬레이션 (테스트용)
            if (simulateFailure) {
                throw new RuntimeException("결제 처리 중 오류 발생 (잔액 부족)");
            }

            // 결제 처리
            Payment payment = new Payment(
                    "PAY-" + orderId,
                    orderId,
                    amount,
                    PaymentStatus.COMPLETED
            );

            payments.put(orderId, payment);

            log.info("✅ [{}] 결제 완료: {}원", SERVICE_NAME, amount);

            return StepResult.success(SERVICE_NAME, Map.of("payment", payment));

        } catch (Exception e) {
            log.error("❌ [{}] 결제 실패: {}", SERVICE_NAME, e.getMessage());
            return StepResult.failure(SERVICE_NAME, e.getMessage());
        }
    }

    @Override
    public StepResult compensate(OrderContext context) {
        try {
            String orderId = context.getOrderId();

            Payment payment = payments.get(orderId);
            if (payment != null) {
                payment.setStatus(PaymentStatus.REFUNDED);
                log.info("🔄 [{}] 환불 완료: {}원", SERVICE_NAME, payment.getAmount());
            }

            return StepResult.success(SERVICE_NAME, Map.of("refundedOrderId", orderId));

        } catch (Exception e) {
            log.error("❌ [{}] 환불 실패: {}", SERVICE_NAME, e.getMessage());
            return StepResult.failure(SERVICE_NAME, e.getMessage());
        }
    }

    /**
     * 실패 시뮬레이션 설정 (테스트용)
     */
    public void setSimulateFailure(boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    /**
     * 결제 조회 (테스트용)
     */
    public Payment getPayment(String orderId) {
        return payments.get(orderId);
    }
}

