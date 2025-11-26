# 情境一：理解現有專案

> 適用場景：接手新專案、維護舊專案、新人交接

## 學習目標

完成本情境後，你將能夠：
- 使用 AI Agent 快速理解陌生的 codebase
- 找出專案的核心邏輯與資料流
- 生成架構文件幫助團隊理解

## 情境設定

```
你剛被分配到一個 legacy 電商專案 (order-api)，
前任工程師已經離職，沒有完整的文件。
你需要在一週內了解這個專案，並處理幾個待修的 bug。
```

## Step 1: 初步探索專案

### Prompt 範例

```
我剛接手 order-api 這個 Spring Boot 專案，前任工程師沒有留下文件。
請幫我快速了解這個專案：

1. 先閱讀 pom.xml 了解使用的 dependency
2. 分析專案的目錄結構
3. 閱讀 README.md (如果存在)
4. 總結這個專案的基本資訊
```

### 預期 AI 回應

AI 會：
1. 讀取 pom.xml 並列出主要的 dependency
2. 探索目錄結構
3. 總結專案的技術棧和基本功能

### Demo 流程圖

```
┌────────────────────────────────────────────────────────────────────────┐
│                         Step 1: 初步探索                               │
└────────────────────────────────────────────────────────────────────────┘

        你的 Prompt                          AI 的行動
            │                                   │
            ▼                                   ▼
    "幫我了解這個專案"              ┌─────────────────────┐
            │                      │  讀取 pom.xml       │
            │                      │  探索目錄結構       │
            │                      │  讀取 README        │
            │                      └─────────────────────┘
            │                                   │
            ▼                                   ▼
    ┌───────────────────────────────────────────────────────────────────┐
    │ 回應：                                                            │
    │ "這是一個 Spring Boot 3.2 專案，使用 Java 17..."                 │
    │ "主要功能是訂單管理，包含 CRUD 和狀態流轉..."                    │
    │ "使用 MySQL 8.0 + Redis 作為資料儲存..."                         │
    └───────────────────────────────────────────────────────────────────┘
```

## Step 2: 識別核心邏輯

### Prompt 範例

```
謝謝你的分析。接下來請幫我找出這個專案的核心邏輯：

1. 找出所有的 @Service 類別，列出它們的主要功能
2. 分析 OrderService（如果存在）的主要方法
3. 畫出核心類別之間的關係圖
4. 識別這個專案與哪些外部服務互動
```

### 預期輸出

```java
// AI 會找出類似這樣的核心類別關係：

OrderController
    └── OrderService
            ├── OrderRepository
            ├── InventoryService (調用庫存服務)
            ├── UserService (驗證用戶)
            └── PaymentService (處理支付)
```

### Mermaid 類別關係圖

```mermaid
classDiagram
    class OrderController {
        +createOrder()
        +getOrder()
        +cancelOrder()
    }

    class OrderService {
        -orderRepository
        -inventoryService
        +createOrder()
        +updateStatus()
        +calculateTotal()
    }

    class OrderRepository {
        +save()
        +findById()
        +findByUserId()
    }

    OrderController --> OrderService
    OrderService --> OrderRepository
    OrderService --> InventoryService
    OrderService --> PaymentService
```

## Step 3: 追蹤特定功能的資料流

### Prompt 範例

```
請幫我追蹤「訂單建立」這個功能的完整資料流：

從用戶發送 POST /api/orders 請求開始，
到訂單資料寫入資料庫結束，
列出中間經過的每一層、每一個方法。

格式要求：
1. 使用步驟編號
2. 每一步說明：類別名稱、方法名稱、做了什麼
3. 標記重要的業務邏輯點
```

### 預期輸出

```
訂單建立資料流分析：

Step 1: OrderController.createOrder()
        └─ 接收 HTTP POST /api/orders
        └─ 請求體解析為 CreateOrderRequest DTO
        └─ 調用 OrderService

Step 2: OrderService.createOrder()
        └─ 🔑 業務邏輯開始
        └─ 驗證用戶存在：userService.getUser(userId)
        └─ 檢查庫存：inventoryService.checkStock(items)
        └─ 計算總價：calculateTotal(items, discounts)

Step 3: OrderService.calculateTotal()
        └─ 取得商品價格
        └─ 套用會員折扣
        └─ 計算運費
        └─ 🔑 價格邏輯在此

Step 4: OrderRepository.save()
        └─ 建立 Order entity
        └─ 寫入 MySQL
        └─ 返回 order ID

Step 5: InventoryService.deductStock()
        └─ 🔑 庫存扣減邏輯
        └─ 使用 Redis 做分布式鎖

Step 6: Response
        └─ 返回 OrderResponse DTO
        └─ HTTP 201 Created
```

## Step 4: 生成架構文件

### Prompt 範例

```
基於你剛才的分析，請幫我生成一份架構文件，
供新進同事快速了解這個專案。

文件需包含：
1. 專案概述
2. 技術棧
3. 目錄結構說明
4. 核心功能模組
5. 資料庫設計重點
6. 與外部服務的互動
7. 開發注意事項

格式：Markdown
風格：簡潔、實用
```

### 預期輸出

AI 會生成類似 `ARCHITECTURE.md` 的文件：

```markdown
# Order-API 架構文件

## 專案概述
訂單服務，負責處理電商平台的訂單生命週期。

## 技術棧
| 類型 | 技術 | 版本 |
|------|------|------|
| 語言 | Java | 17 |
| 框架 | Spring Boot | 3.2 |
| 資料庫 | MySQL | 8.0 |
| 快取 | Redis | 7.0 |

## 目錄結構
...
```

## 實戰練習

### 練習 1: 探索 User-API

```
請用相同的方式分析 user-api 專案：
1. 這個服務的主要功能是什麼？
2. 用戶資料如何儲存？
3. 與其他服務如何互動？
```

### 練習 2: 找出潛在問題

```
分析完專案後，請從以下角度找出潛在問題：
1. 程式碼品質
2. 效能瓶頸
3. 安全風險
```

## 常見問題

### Q: 專案太大，AI 無法一次看完怎麼辦？

**A:** 使用漸進式探索：
1. 先看目錄結構
2. 根據你關心的功能，針對性地讀取相關檔案
3. 逐步深入，不要一次要求看完全部

### Q: AI 的分析結果如何驗證？

**A:**
1. 執行程式碼，確認 API 行為
2. 查看單元測試，了解預期行為
3. 與現有團隊成員確認

### Q: Legacy code 沒有註解、命名混亂怎麼辦？

**A:**
```
"這個專案命名不夠清楚，請幫我：
1. 根據方法的實際行為推斷其功能
2. 追蹤資料流來理解邏輯
3. 對於不確定的地方，列出需要向團隊確認的問題"
```

## 重點回顧

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                      理解專案的 AI 輔助流程                                  │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│   1. 初步探索：pom.xml → 目錄結構 → README                                  │
│                                                                              │
│   2. 識別核心：Service 類別 → 主要方法 → 類別關係                           │
│                                                                              │
│   3. 追蹤資料流：API 進入點 → 業務邏輯 → 資料存取                           │
│                                                                              │
│   4. 生成文件：架構概述 → 模組說明 → 開發指南                               │
│                                                                              │
│   💡 關鍵技巧：                                                              │
│   • 漸進式深入，不要一次問太多                                              │
│   • 針對具體功能追蹤，而非全面瀏覽                                          │
│   • 請 AI 標記重要的業務邏輯點                                              │
│   • 驗證 AI 的分析結果                                                      │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 下一步

→ [02-production-debugging.md](./02-production-debugging.md)
