package com.example.saga.payment;

import com.example.saga.common.activity.PaymentActivities;
import io.temporal.failure.ApplicationFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 결제 서비스 Activity 구현체
 */
@Component
public class PaymentActivitiesImpl implements PaymentActivities {

    private static final Logger log = LoggerFactory.getLogger(PaymentActivitiesImpl.class);

    // 메모리 기반 결제 저장소 (실제로는 DB 사용)
    private final Map<String, Payment> payments = new ConcurrentHashMap<>();

    // 테스트용 실패 시뮬레이션 플래그
    private boolean simulateFailure = false;

    @Override
    public String processPayment(String orderId, BigDecimal amount) throws InterruptedException {
        // 실패 시뮬레이션 (테스트용)
        if (simulateFailure) {
            log.error("❌ [PaymentService] 결제 실패: 잔액 부족");
            throw ApplicationFailure.newFailure("결제 처리 중 오류 발생 (잔액 부족)", "PAYMENT_FAILED");
        }

        String paymentId = "PAY-" + orderId;

        Payment payment = new Payment(
                paymentId,
                orderId,
                amount,
                PaymentStatus.COMPLETED
        );

        payments.put(orderId, payment);
        Thread.sleep(5000);

        log.info("✅ [PaymentService] 결제 완료: {}원", amount);

        return paymentId;
    }

    @Override
    public void refundPayment(String orderId) {
        Payment payment = payments.get(orderId);
        if (payment != null) {
            payment.setStatus(PaymentStatus.REFUNDED);
            log.info("🔄 [PaymentService] 환불 완료: {}원", payment.getAmount());
        }
    }

    /**
     * 실패 시뮬레이션 설정 (테스트용)
     */
    public void setSimulateFailure(boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    /**
     * 실패 시뮬레이션 상태 조회
     */
    public boolean isSimulateFailure() {
        return simulateFailure;
    }

    /**
     * 결제 조회 (테스트용)
     */
    public Payment getPayment(String orderId) {
        return payments.get(orderId);
    }
}

