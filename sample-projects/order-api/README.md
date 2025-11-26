# Order API - 訂單服務

> 電商後台訂單管理微服務

## 功能概述

- 訂單建立與管理
- 訂單狀態流轉
- 與其他服務整合 (user-api, product-api, store-api)

## 技術棧

- Java 17
- Spring Boot 3.2.0
- MySQL 8.0
- Redis 7.0

## 目錄結構

```
src/main/java/com/example/order/
├── controller/
│   └── OrderController.java
├── service/
│   ├── OrderService.java
│   └── impl/
│       └── OrderServiceImpl.java
├── repository/
│   └── OrderRepository.java
├── domain/
│   ├── entity/
│   │   ├── Order.java
│   │   └── OrderItem.java
│   └── dto/
│       ├── request/
│       │   └── CreateOrderRequest.java
│       └── response/
│           └── OrderResponse.java
├── exception/
│   ├── OrderNotFoundException.java
│   └── InsufficientStockException.java
└── config/
    └── WebConfig.java
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/orders | 建立訂單 |
| GET | /api/v1/orders/{id} | 取得訂單詳情 |
| PUT | /api/v1/orders/{id}/status | 更新訂單狀態 |
| DELETE | /api/v1/orders/{id} | 取消訂單 |

## 訂單狀態流轉

```
PENDING → PAID → SHIPPED → COMPLETED
    │        │       │
    └────────┴───────┴───→ CANCELLED
```

## 啟動方式

```bash
./mvnw spring-boot:run
```

## 測試

```bash
./mvnw test
```
