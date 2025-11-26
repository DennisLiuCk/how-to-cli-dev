# 情境三：專案文件撰寫

> 適用場景：需求分析、API 文件、架構文件、技術規格書

## 學習目標

完成本情境後，你將能夠：
- 使用 AI 生成符合專案風格的技術文件
- 撰寫 API 文件
- 產出需求分析文件
- 維護架構設計文件

## 情境設定

```
PM 要求你在實作新功能前，先撰寫技術設計文件。
包含 API 設計、資料庫設計、流程說明。
同時需要更新現有的 API 文件。
```

## 文件類型一覽

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           技術文件金字塔                                     │
└─────────────────────────────────────────────────────────────────────────────┘

                        ┌─────────────────┐
                       ╱   架構決策文件    ╲
                      ╱   (為什麼這樣設計)  ╲
                     ├─────────────────────┤
                    ╱     技術設計文件       ╲
                   ╱    (怎麼實作這個功能)    ╲
                  ├───────────────────────────┤
                 ╱        API 文件             ╲
                ╱      (怎麼使用這個 API)       ╲
               ├─────────────────────────────────┤
              ╱         程式碼註解               ╲
             ╱       (這段程式碼做什麼)           ╲
            └───────────────────────────────────────┘
```

## Step 1: 需求分析文件

### 情境

```
PM 提供的需求：
"我們需要一個新功能，讓店家可以設定商品的預購功能，
 預購商品可以在正式開賣前接受訂單，
 並在指定日期自動開始出貨。"
```

### Prompt 範例

```markdown
我收到一個新需求：讓店家設定商品預購功能。

PM 的原始需求描述：
"""
店家可以設定商品的預購功能，
預購商品可以在正式開賣前接受訂單，
並在指定日期自動開始出貨。
"""

請幫我撰寫需求分析文件，包含：

1. **功能概述**：簡述這個功能的目的

2. **User Stories**：以 "As a [role], I want [feature], so that [benefit]" 格式

3. **Acceptance Criteria**：使用 Given-When-Then 格式

4. **邊界情況**：需要考慮的特殊情況

5. **問題與待確認事項**：需要跟 PM 確認的問題

請參考我們現有的專案架構 (電商系統、Spring Boot、MySQL)
```

### 預期 AI 輸出

```markdown
# 預購功能 - 需求分析文件

## 1. 功能概述

預購功能允許店家設定商品在正式開賣前接受訂單，
系統會在指定的開賣日期自動將預購訂單轉為正式訂單並開始出貨流程。

## 2. User Stories

### US-1: 店家設定預購
As a 店家
I want 設定商品為預購模式並指定開賣日期
So that 我可以提前收集訂單，預估銷量

### US-2: 用戶預購
As a 消費者
I want 預購尚未開賣的商品
So that 我可以確保在開賣時能購買到

### US-3: 自動處理
As a 系統
I want 在開賣日期自動處理預購訂單
So that 不需要人工介入

## 3. Acceptance Criteria

### AC-1: 設定預購
```gherkin
Given 店家在商品編輯頁面
When 設定商品為預購模式，並指定開賣日期為 2024-02-01
Then 商品狀態變更為「預購中」
And 商品頁面顯示「預計 2024-02-01 開賣」
```

### AC-2: 預購下單
```gherkin
Given 消費者瀏覽預購商品
When 點擊「預購」按鈕並完成結帳
Then 建立預購訂單，狀態為「待開賣」
And 發送預購成功通知給消費者
```

### AC-3: 自動開賣
```gherkin
Given 預購商品開賣日期為今天
When 系統執行排程任務 (每日 00:00)
Then 商品狀態變更為「販售中」
And 所有預購訂單狀態變更為「準備出貨」
And 發送開賣通知給預購用戶
```

## 4. 邊界情況

| 情況 | 處理方式 |
|------|----------|
| 預購期間庫存不足 | 依預購順序決定，超額部分退款 |
| 用戶取消預購 | 開賣前可免費取消 |
| 店家取消預購 | 全額退款並通知用戶 |
| 開賣日期修改 | 通知所有預購用戶 |

## 5. 待確認事項

- [ ] 預購是否需要付訂金？還是開賣後才扣款？
- [ ] 預購商品的庫存如何管理？是否獨立計算？
- [ ] 開賣日期可以提前嗎？
- [ ] 預購訂單是否計入店家銷量統計？
```

## Step 2: 技術設計文件

### Prompt 範例

```markdown
基於剛才的需求分析，請幫我撰寫技術設計文件。

需參考現有專案架構：
- @product-api/ (商品服務)
- @order-api/ (訂單服務)
- Database: MySQL

需包含：

1. **架構概述**：說明這個功能如何融入現有架構

2. **API 設計**：RESTful API endpoint 設計

3. **資料庫設計**：需要新增/修改的 table 和欄位

4. **流程設計**：使用 sequence diagram 說明主要流程

5. **排程任務設計**：開賣自動處理

6. **技術注意事項**：效能、安全、相容性考量
```

### 預期 AI 輸出

```markdown
# 預購功能 - 技術設計文件

## 1. 架構概述

```
                    ┌─────────────┐
                    │   Gateway   │
                    └──────┬──────┘
                           │
         ┌─────────────────┼─────────────────┐
         │                 │                 │
         ▼                 ▼                 ▼
   ┌───────────┐    ┌───────────┐    ┌───────────┐
   │ product   │    │  order    │    │  notify   │
   │   api     │    │   api     │    │   api     │
   │           │    │           │    │           │
   │ +預購設定 │    │ +預購訂單 │    │ +預購通知 │
   └─────┬─────┘    └─────┬─────┘    └───────────┘
         │                │
         └────────┬───────┘
                  ▼
            ┌──────────┐
            │  MySQL   │
            └──────────┘
```

## 2. API 設計

### 2.1 店家設定預購

```http
PUT /api/v1/products/{productId}/pre-order
Content-Type: application/json
Authorization: Bearer {store_token}

{
  "enabled": true,
  "releaseDate": "2024-02-01T00:00:00Z",
  "preOrderLimit": 100,
  "depositRequired": false
}

Response 200:
{
  "productId": "prod_123",
  "preOrderStatus": "ACTIVE",
  "releaseDate": "2024-02-01T00:00:00Z",
  "currentPreOrders": 0,
  "preOrderLimit": 100
}
```

### 2.2 建立預購訂單

```http
POST /api/v1/orders/pre-order
Content-Type: application/json
Authorization: Bearer {user_token}

{
  "productId": "prod_123",
  "quantity": 2,
  "shippingAddressId": "addr_456"
}

Response 201:
{
  "orderId": "order_789",
  "type": "PRE_ORDER",
  "status": "PENDING_RELEASE",
  "expectedReleaseDate": "2024-02-01T00:00:00Z"
}
```

## 3. 資料庫設計

### 3.1 新增 Table: product_pre_order_config

```sql
CREATE TABLE product_pre_order_config (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL,
    enabled         BOOLEAN DEFAULT FALSE,
    release_date    DATETIME NOT NULL,
    pre_order_limit INT,
    deposit_rate    DECIMAL(3,2) DEFAULT 0,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (product_id) REFERENCES products(id),
    INDEX idx_release_date (release_date)
);
```

### 3.2 修改 orders Table

```sql
ALTER TABLE orders
ADD COLUMN order_type ENUM('NORMAL', 'PRE_ORDER') DEFAULT 'NORMAL',
ADD COLUMN pre_order_release_date DATETIME NULL;
```

## 4. 流程設計

### 4.1 預購下單流程

```mermaid
sequenceDiagram
    participant User
    participant OrderAPI
    participant ProductAPI
    participant DB

    User->>OrderAPI: POST /orders/pre-order
    OrderAPI->>ProductAPI: 檢查商品預購狀態
    ProductAPI->>DB: 查詢 pre_order_config
    DB-->>ProductAPI: 預購配置
    ProductAPI-->>OrderAPI: 可預購

    OrderAPI->>DB: 檢查預購數量限制
    alt 未達限制
        OrderAPI->>DB: 建立預購訂單
        OrderAPI-->>User: 201 Created
    else 已達限制
        OrderAPI-->>User: 400 預購已滿
    end
```

## 5. 排程任務設計

```java
@Scheduled(cron = "0 0 0 * * *")  // 每天凌晨
public void processPreOrderRelease() {
    // 1. 查詢今天需要開賣的商品
    // 2. 更新商品狀態為 ON_SALE
    // 3. 更新相關預購訂單狀態為 PENDING_SHIPMENT
    // 4. 發送通知給預購用戶
}
```

## 6. 技術注意事項

### 效能
- 使用 Redis 快取預購狀態，減少 DB 查詢
- 預購限制使用 Redis 原子操作計數

### 安全
- 驗證用戶身份
- 防止重複預購 (同一用戶)

### 相容性
- 新增欄位設預設值，確保向後相容
- API 版本控制 (/api/v1/...)
```

## Step 3: API 文件

### Prompt 範例

```markdown
請根據 @OrderController.java 生成完整的 API 文件。

格式要求：
1. 使用 Markdown
2. 每個 endpoint 包含：
   - HTTP Method + Path
   - Description
   - Request Headers
   - Request Parameters/Body (with example)
   - Response (with example)
   - Error Codes
3. 參考現有的 @docs/api/user-api.md 風格

輸出格式：可直接作為 API 文件使用
```

### 預期輸出

```markdown
# Order API Documentation

## Base URL
`https://api.example.com/api/v1`

## Authentication
All endpoints require Bearer token authentication.
```
Authorization: Bearer {access_token}
```

---

## Endpoints

### Create Order

Creates a new order from the user's cart.

**Endpoint:** `POST /orders`

**Request Headers:**
| Header | Required | Description |
|--------|----------|-------------|
| Authorization | Yes | Bearer token |
| Content-Type | Yes | application/json |

**Request Body:**
```json
{
  "cartId": "cart_123",
  "shippingAddressId": "addr_456",
  "paymentMethodId": "pm_789",
  "note": "Please leave at door"
}
```

**Response 201:**
```json
{
  "orderId": "order_abc123",
  "status": "PENDING_PAYMENT",
  "totalAmount": 1500.00,
  "createdAt": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
| Code | Message | Description |
|------|---------|-------------|
| 400 | INVALID_CART | Cart is empty or invalid |
| 400 | INSUFFICIENT_STOCK | One or more items out of stock |
| 401 | UNAUTHORIZED | Invalid or missing token |
| 404 | ADDRESS_NOT_FOUND | Shipping address not found |

---

### Get Order

Retrieves order details by order ID.

**Endpoint:** `GET /orders/{orderId}`

...
```

## Step 4: 維護現有文件

### Prompt 範例

```markdown
我剛對 OrderService 做了以下修改：
1. 新增了 cancelOrder 方法
2. createOrder 新增了 couponCode 參數

請幫我：
1. 更新 @docs/api/order-api.md 加入新的 API
2. 更新 @README.md 的 API 列表
3. 確保文件風格一致
```

## 文件撰寫技巧

### 技巧 1: 提供參考範例

```
❌ "寫 API 文件"
✅ "請參考 @docs/api/user-api.md 的格式撰寫 Order API 文件"
```

### 技巧 2: 指定受眾

```
"這份文件的讀者是：
- 其他後端工程師
- 前端開發人員
- 需要了解 API 的 QA"
```

### 技巧 3: 使用圖表

```
"請使用 Mermaid 語法繪製：
- 流程圖 (flowchart)
- 序列圖 (sequenceDiagram)
- 類別圖 (classDiagram)"
```

## 重點回顧

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        文件撰寫的 AI 輔助流程                                │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│   📋 需求分析文件                                                           │
│      • 提供原始需求描述                                                     │
│      • 要求 User Stories + Acceptance Criteria                             │
│      • 請 AI 列出待確認事項                                                │
│                                                                              │
│   🏗️  技術設計文件                                                           │
│      • 提供現有專案架構作為參考                                             │
│      • 要求 API + DB + 流程設計                                            │
│      • 使用圖表說明架構                                                     │
│                                                                              │
│   📖 API 文件                                                               │
│      • 直接從程式碼生成                                                     │
│      • 提供範例風格參考                                                     │
│      • 包含 request/response 範例                                          │
│                                                                              │
│   💡 關鍵技巧                                                               │
│      • 指定文件格式 (Markdown, etc.)                                       │
│      • 提供參考範例                                                         │
│      • 使用 Mermaid 繪製圖表                                               │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 下一步

→ [04-unit-testing.md](./04-unit-testing.md)
