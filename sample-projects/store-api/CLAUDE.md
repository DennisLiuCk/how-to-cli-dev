# Store API - Claude Code 專案設定

## 專案概述

電商後台店家管理服務，負責處理店家資訊的建立、查詢、更新與狀態管理。

## 技術棧

| 類型 | 技術 | 版本 |
|------|------|------|
| 語言 | Java | 17 |
| 框架 | Spring Boot | 3.2 |
| 資料庫 | MySQL | 8.0 |
| 快取 | Redis | 7.0 |

## 目錄結構

```
src/main/java/com/example/store/
├── controller/     # REST API 入口，處理 HTTP 請求
├── service/        # 業務邏輯，interface + impl 分離
├── repository/     # 資料存取層，使用 Spring Data JPA
├── domain/
│   ├── entity/     # JPA 實體
│   └── dto/        # Request/Response DTO
├── exception/      # 自定義例外
└── config/         # Spring 設定類別
```

## 程式碼規範

### 命名規範
- Controller: `{Entity}Controller`
- Service Interface: `{Entity}Service`
- Service Impl: `{Entity}ServiceImpl`
- Request DTO: `{Action}{Entity}Request`
- Response DTO: `{Entity}Response`

### 註解使用
- 使用 Lombok `@Slf4j` 記錄日誌
- 使用 Lombok `@RequiredArgsConstructor` 進行建構子注入
- 使用 Bean Validation 進行輸入驗證

### 交易管理
- 所有修改操作需加 `@Transactional`
- 查詢操作加 `@Transactional(readOnly = true)`

## 建置與測試指令

```bash
# 建置
./mvnw clean package

# 執行測試
./mvnw test

# 執行單一測試類別
./mvnw test -Dtest=StoreServiceTest

# 啟動應用
./mvnw spring-boot:run
```

## API 慣例

- Base Path: `/api/v1/stores`
- 成功建立回傳 201 Created
- 成功查詢回傳 200 OK
- 成功刪除回傳 204 No Content
- 找不到資源回傳 404 Not Found
- 驗證失敗回傳 400 Bad Request

## 狀態機規則

店家狀態轉換規則：
- PENDING_REVIEW → ACTIVE, CLOSED
- ACTIVE → SUSPENDED, CLOSED
- SUSPENDED → ACTIVE, CLOSED
- CLOSED → 不可轉換

## 注意事項

1. 店家名稱不可重複
2. 關閉的店家不可再編輯
3. 評分計算採用加權平均
4. 營業時間檢查需考慮時區
