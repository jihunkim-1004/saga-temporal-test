# Saga 패턴 - Temporal.io 기반 MSA 예제

멀티모듈 간 분산 트랜잭션을 **Temporal.io** + **진정한 MSA 구조**로 처리하는 Spring Boot 예제입니다.

## 🏗️ MSA 아키텍처

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│  Order Service  │     │ Payment Service │     │Inventory Service│
│   (port 8081)   │     │   (port 8082)   │     │   (port 8083)   │
│  ┌───────────┐  │     │  ┌───────────┐  │     │  ┌───────────┐  │
│  │  Worker   │  │     │  │  Worker   │  │     │  │  Worker   │  │
│  │ (Activity)│  │     │  │ (Activity)│  │     │  │ (Activity)│  │
│  └─────┬─────┘  │     │  └─────┬─────┘  │     │  └─────┬─────┘  │
└────────┼────────┘     └────────┼────────┘     └────────┼────────┘
         │                       │                       │
         │    ORDER_TASK_QUEUE   │  PAYMENT_TASK_QUEUE   │ INVENTORY_TASK_QUEUE
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌────────────▼────────────┐
                    │    Temporal Server      │
                    │      (port 7233)        │
                    └────────────┬────────────┘
                                 │
                    ┌────────────▼────────────┐
                    │   Saga Orchestrator     │
                    │   (Workflow만 실행)      │
                    │      (port 8080)        │
                    │                         │
                    │  ORCHESTRATOR_TASK_QUEUE │
                    └─────────────────────────┘
```

## 📦 프로젝트 구조

```
saga-test/
├── saga-common/           # 공통 (Activity 인터페이스, DTO) - 라이브러리
├── order-service/         # 🟢 독립 실행 앱 (포트 8081)
│   ├── OrderActivitiesImpl
│   └── TemporalWorkerConfig (ORDER_TASK_QUEUE)
├── payment-service/       # 🟢 독립 실행 앱 (포트 8082)
│   ├── PaymentActivitiesImpl
│   └── TemporalWorkerConfig (PAYMENT_TASK_QUEUE)
├── inventory-service/     # 🟢 독립 실행 앱 (포트 8083)
│   ├── InventoryActivitiesImpl
│   └── TemporalWorkerConfig (INVENTORY_TASK_QUEUE)
├── saga-orchestrator/     # 🎯 독립 실행 앱 (포트 8080)
│   ├── OrderSagaWorkflowImpl (Workflow만!)
│   └── Swagger UI
└── docker-compose.yml     # Temporal Server
```

## 💡 핵심 포인트

### 각 서비스는 완전히 독립적!

```java
// OrderSagaWorkflowImpl.java (Orchestrator)

// 각 Activity는 서로 다른 Task Queue로 전송!
private final OrderActivities orderActivities = 
    Workflow.newActivityStub(OrderActivities.class, 
        createActivityOptions("ORDER_TASK_QUEUE"));  // → Order Service

private final PaymentActivities paymentActivities = 
    Workflow.newActivityStub(PaymentActivities.class, 
        createActivityOptions("PAYMENT_TASK_QUEUE")); // → Payment Service

private final InventoryActivities inventoryActivities = 
    Workflow.newActivityStub(InventoryActivities.class, 
        createActivityOptions("INVENTORY_TASK_QUEUE")); // → Inventory Service
```

### 서비스 간 의존성 없음!

```groovy
// saga-orchestrator/build.gradle

dependencies {
    implementation project(':saga-common')  // 인터페이스만!
    
    // ❌ 각 서비스 모듈에 의존하지 않음
    // implementation project(':order-service')
    // implementation project(':payment-service')
    // implementation project(':inventory-service')
}
```

## 🚀 실행 방법

### 1. Temporal Server 시작

```bash
docker-compose up -d

# 상태 확인 (약 30초 소요)
docker-compose ps
```

### 2. 각 서비스 실행 (터미널 4개)

```bash
# 터미널 1: Order Service
./gradlew :order-service:bootRun

# 터미널 2: Payment Service
./gradlew :payment-service:bootRun

# 터미널 3: Inventory Service
./gradlew :inventory-service:bootRun

# 터미널 4: Orchestrator
./gradlew :saga-orchestrator:bootRun
```

### 3. 테스트

**Swagger UI**: http://localhost:8080/swagger-ui.html

**Temporal Web UI**: http://localhost:8088

## 📡 API 엔드포인트

### Orchestrator (8080)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/orders` | 주문 생성 (Saga 실행) |
| POST | `/api/orders/test/sample` | 샘플 주문 테스트 |
| GET | `/api/orders/health` | 헬스 체크 |

### Payment Service (8082)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/payment/settings/failure?enabled=true` | 결제 실패 시뮬레이션 |
| GET | `/api/payment/settings` | 현재 설정 조회 |

### Inventory Service (8083)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/inventory/settings/failure?enabled=true` | 재고 부족 시뮬레이션 |
| GET | `/api/inventory/stock` | 재고 조회 |
| GET | `/api/inventory/settings` | 현재 설정 조회 |

## 🧪 테스트 시나리오

### 1. 정상 주문
```bash
curl -X POST http://localhost:8080/api/orders/test/sample
```

### 2. 결제 실패 테스트
```bash
# 결제 실패 활성화
curl -X POST "http://localhost:8082/api/payment/settings/failure?enabled=true"

# 주문 시도 → 실패 → 주문 롤백
curl -X POST http://localhost:8080/api/orders/test/sample

# 다시 비활성화
curl -X POST "http://localhost:8082/api/payment/settings/failure?enabled=false"
```

### 3. 재고 부족 테스트
```bash
# 재고 부족 활성화
curl -X POST "http://localhost:8083/api/inventory/settings/failure?enabled=true"

# 주문 시도 → 실패 → 결제 환불 + 주문 취소
curl -X POST http://localhost:8080/api/orders/test/sample

# 다시 비활성화
curl -X POST "http://localhost:8083/api/inventory/settings/failure?enabled=false"
```

## 🔄 Saga 실행 흐름

```
[Orchestrator]                    [Temporal Server]
     │                                   │
     │ ─── Start Workflow ──────────────>│
     │                                   │
     │                    [Order Service Worker]
     │                           │
     │<── ORDER_TASK_QUEUE ─────>│ createOrder()
     │                           │
     │                   [Payment Service Worker]
     │                           │
     │<── PAYMENT_TASK_QUEUE ───>│ processPayment()
     │                           │
     │                  [Inventory Service Worker]
     │                           │
     │<── INVENTORY_TASK_QUEUE ─>│ reserveInventory()
     │                           │
     │<── Workflow Complete ─────│
```

### 실패 시 보상 트랜잭션

```
[Inventory 실패!]
     │
     ├── INVENTORY_TASK_QUEUE → reserveInventory() ❌
     │
     │   🔄 보상 트랜잭션 시작 (역순)
     │
     ├── PAYMENT_TASK_QUEUE → refundPayment() ✅
     │
     └── ORDER_TASK_QUEUE → cancelOrder() ✅
```

## 🛠️ 기술 스택

- Java 17
- Spring Boot 3.2.0
- Temporal SDK 1.22.3
- Gradle 8.5
- Docker & Docker Compose
- Swagger (springdoc-openapi)

## 📚 참고

- [Temporal.io 공식 문서](https://docs.temporal.io/)
- [Temporal Java SDK](https://github.com/temporalio/sdk-java)
- [Saga Pattern](https://microservices.io/patterns/data/saga.html)
