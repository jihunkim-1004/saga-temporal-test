package com.example.saga.inventory;

import com.example.saga.common.activity.InventoryActivities;
import com.example.saga.common.dto.OrderItem;
import io.temporal.failure.ApplicationFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 재고 서비스 Activity 구현체
 */
@Component
public class InventoryActivitiesImpl implements InventoryActivities {

    private static final Logger log = LoggerFactory.getLogger(InventoryActivitiesImpl.class);

    // 메모리 기반 재고 저장소 (실제로는 DB 사용)
    private final Map<String, Integer> inventory = new ConcurrentHashMap<>();

    // 예약된 재고 기록 (롤백용)
    private final Map<String, List<ReservedItem>> reservations = new ConcurrentHashMap<>();

    // 테스트용 실패 시뮬레이션 플래그
    private boolean simulateFailure = false;

    public InventoryActivitiesImpl() {
        // 초기 재고 설정
        inventory.put("ITEM-001", 100);
        inventory.put("ITEM-002", 50);
        inventory.put("ITEM-003", 30);
    }

    @Override
    public void reserveInventory(String orderId, List<OrderItem> items) {
        // 실패 시뮬레이션 (테스트용)
        if (simulateFailure) {
            log.error("❌ [InventoryService] 재고 차감 실패: 재고 부족!");
            throw ApplicationFailure.newFailure("재고 부족!", "INVENTORY_FAILED");
        }

        List<ReservedItem> reservedItems = new ArrayList<>();

        for (OrderItem item : items) {
            String itemId = item.getItemId();
            int quantity = item.getQuantity();
            int currentStock = inventory.getOrDefault(itemId, 0);

            if (currentStock < quantity) {
                // 이미 차감한 재고 롤백
                rollbackReserved(reservedItems);
                throw ApplicationFailure.newFailure(
                        "재고 부족: " + itemId + " (현재: " + currentStock + ", 필요: " + quantity + ")",
                        "INVENTORY_INSUFFICIENT"
                );
            }

            inventory.put(itemId, currentStock - quantity);
            reservedItems.add(new ReservedItem(itemId, quantity));
        }

        // 예약 기록 저장 (롤백용)
        reservations.put(orderId, reservedItems);

        log.info("✅ [InventoryService] 재고 차감 완료: {}개 상품", items.size());
    }

    @Override
    public void releaseInventory(String orderId) {
        List<ReservedItem> reserved = reservations.get(orderId);
        if (reserved != null) {
            rollbackReserved(reserved);
            reservations.remove(orderId);
            log.info("🔄 [InventoryService] 재고 복구 완료");
        }
    }

    private void rollbackReserved(List<ReservedItem> reservedItems) {
        for (ReservedItem item : reservedItems) {
            int current = inventory.getOrDefault(item.getItemId(), 0);
            inventory.put(item.getItemId(), current + item.getQuantity());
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
     * 재고 조회 (테스트용)
     */
    public int getStock(String itemId) {
        return inventory.getOrDefault(itemId, 0);
    }

    /**
     * 예약된 재고 아이템
     */
    public static class ReservedItem {
        private final String itemId;
        private final int quantity;

        public ReservedItem(String itemId, int quantity) {
            this.itemId = itemId;
            this.quantity = quantity;
        }

        public String getItemId() {
            return itemId;
        }

        public int getQuantity() {
            return quantity;
        }
    }
}

