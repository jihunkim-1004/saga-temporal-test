package com.example.saga.inventory.controller;

import com.example.saga.inventory.InventoryActivitiesImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Inventory Service 테스트/설정 API
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryActivitiesImpl inventoryActivities;

    public InventoryController(InventoryActivitiesImpl inventoryActivities) {
        this.inventoryActivities = inventoryActivities;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Inventory Service is running!");
    }

    @GetMapping("/stock")
    public ResponseEntity<Map<String, Integer>> getStock() {
        return ResponseEntity.ok(Map.of(
                "ITEM-001", inventoryActivities.getStock("ITEM-001"),
                "ITEM-002", inventoryActivities.getStock("ITEM-002"),
                "ITEM-003", inventoryActivities.getStock("ITEM-003")
        ));
    }

    @PostMapping("/settings/failure")
    public ResponseEntity<Map<String, Object>> setFailure(@RequestParam boolean enabled) {
        inventoryActivities.setSimulateFailure(enabled);
        return ResponseEntity.ok(Map.of(
                "service", "inventory-service",
                "simulateFailure", enabled
        ));
    }

    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSettings() {
        return ResponseEntity.ok(Map.of(
                "service", "inventory-service",
                "simulateFailure", inventoryActivities.isSimulateFailure()
        ));
    }
}

