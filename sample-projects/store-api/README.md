# Store API - 店家服務

電商後台店家管理微服務

## 功能概述

- 店家資訊管理 (CRUD)
- 店家營業狀態管理
- 店家評價統計
- 與其他服務整合 (product-api, order-api)

## 技術棧

- Java 17
- Spring Boot 3.2.0
- MySQL 8.0
- Redis 7.0

## 目錄結構

```
src/main/java/com/example/store/
├── controller/
│   └── StoreController.java
├── service/
│   ├── StoreService.java
│   └── impl/
│       └── StoreServiceImpl.java
├── repository/
│   └── StoreRepository.java
├── domain/
│   ├── entity/
│   │   ├── Store.java
│   │   └── StoreStatus.java
│   └── dto/
│       ├── request/
│       │   ├── CreateStoreRequest.java
│       │   └── UpdateStoreRequest.java
│       └── response/
│           └── StoreResponse.java
├── exception/
│   ├── StoreNotFoundException.java
│   └── DuplicateStoreException.java
└── config/
    └── WebConfig.java
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/stores | 建立店家 |
| GET | /api/v1/stores/{id} | 取得店家詳情 |
| GET | /api/v1/stores | 取得店家列表 |
| PUT | /api/v1/stores/{id} | 更新店家資訊 |
| PUT | /api/v1/stores/{id}/status | 更新營業狀態 |
| DELETE | /api/v1/stores/{id} | 停用店家 |

## 店家狀態

```
PENDING_REVIEW → ACTIVE → SUSPENDED
       │            │          │
       └────────────┴──────────┴───→ CLOSED
```

## 建置與執行

```bash
# 建置
./mvnw clean package

# 測試
./mvnw test

# 啟動
./mvnw spring-boot:run
```

## CLAUDE.md

此專案包含 CLAUDE.md 設定檔，供 Claude Code 了解專案結構與規範。
