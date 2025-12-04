package com.example.saga.payment.controller;

import com.example.saga.payment.PaymentActivitiesImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Payment Service 테스트/설정 API
 */
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentActivitiesImpl paymentActivities;

    public PaymentController(PaymentActivitiesImpl paymentActivities) {
        this.paymentActivities = paymentActivities;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Payment Service is running!");
    }

    @PostMapping("/settings/failure")
    public ResponseEntity<Map<String, Object>> setFailure(@RequestParam boolean enabled) {
        paymentActivities.setSimulateFailure(enabled);
        return ResponseEntity.ok(Map.of(
                "service", "payment-service",
                "simulateFailure", enabled
        ));
    }

    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSettings() {
        return ResponseEntity.ok(Map.of(
                "service", "payment-service",
                "simulateFailure", paymentActivities.isSimulateFailure()
        ));
    }
}

