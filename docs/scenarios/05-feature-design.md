# 情境五：依照現有架構設計新需求

> 適用場景：新功能開發、架構一致性維護、擴展現有系統

## 學習目標

完成本情境後，你將能夠：
- 讓 AI 理解現有專案架構和程式碼風格
- 生成符合專案慣例的新功能程式碼
- 確保新功能與現有系統整合良好

## 情境設定

```
你需要在 order-api 中新增「訂單備註」功能：
- 用戶可以在建立訂單時添加備註
- 店家可以看到備註
- 備註可以在出貨前修改

你需要確保新功能符合現有的架構模式。
```

## Step 1: 讓 AI 理解現有架構

### Prompt 範例

```markdown
我需要在 order-api 中新增一個功能。
在開始之前，請先分析專案的現有架構：

1. 閱讀以下檔案，了解專案結構：
   - @pom.xml
   - @src/main/java/com/example/order/

2. 分析現有的程式碼模式：
   - Controller 如何處理請求
   - Service 層的設計模式
   - Repository 的使用方式
   - DTO 的命名和結構

3. 識別專案使用的慣例：
   - 命名規範
   - 例外處理方式
   - 驗證邏輯位置
   - 日誌記錄方式

請總結這個專案的架構模式，我後續會請你依照這些模式開發新功能。
```

### 預期 AI 回應

```markdown
## Order-API 架構分析

### 專案結構
```
src/main/java/com/example/order/
├── controller/          # REST API 入口
│   └── OrderController.java
├── service/             # 業務邏輯
│   ├── OrderService.java
│   └── impl/
│       └── OrderServiceImpl.java
├── repository/          # 資料存取
│   └── OrderRepository.java
├── domain/              # 實體
│   ├── entity/
│   │   └── Order.java
│   └── dto/
│       ├── request/
│       │   └── CreateOrderRequest.java
│       └── response/
│           └── OrderResponse.java
├── exception/           # 例外
│   └── OrderNotFoundException.java
└── config/              # 設定
    └── WebConfig.java
```

### 程式碼模式

#### Controller 模式
```java
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> create(
            @Valid @RequestBody CreateOrderRequest request) {
        Order order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(OrderResponse.from(order));
    }
}
```

#### Service 模式
- 使用 interface + impl 分離
- 使用 @Transactional 管理交易
- 依賴注入使用 constructor injection

#### 慣例
- DTO 命名：{Action}{Entity}Request/Response
- 驗證：使用 @Valid + Bean Validation
- 例外：自定義例外繼承 RuntimeException
- 日誌：使用 @Slf4j
```

## Step 2: 設計新功能架構

### Prompt 範例

```markdown
了解專案架構後，請幫我設計「訂單備註」功能。

功能需求：
1. 用戶建立訂單時可添加備註 (最多 500 字)
2. 店家可以查看訂單備註
3. 用戶可以在出貨前修改備註

請設計：
1. 需要修改/新增的檔案列表
2. 資料庫 schema 修改
3. API endpoint 設計
4. 修改現有程式碼的地方

請確保設計符合專案現有的架構模式。
```

### 預期 AI 輸出

```markdown
## 訂單備註功能 - 設計方案

### 需要修改/新增的檔案

#### 修改現有檔案
1. `Order.java` - 新增 note 欄位
2. `CreateOrderRequest.java` - 新增 note 欄位
3. `OrderResponse.java` - 新增 note 欄位
4. `OrderService.java` - 新增 updateNote 方法簽名
5. `OrderServiceImpl.java` - 實作 updateNote
6. `OrderController.java` - 新增 updateNote endpoint

#### 新增檔案
1. `UpdateOrderNoteRequest.java` - 更新備註的 request DTO
2. `CannotModifyOrderException.java` - 訂單無法修改的例外

### 資料庫修改

```sql
ALTER TABLE orders
ADD COLUMN note VARCHAR(500) NULL COMMENT '訂單備註';
```

### API 設計

#### 建立訂單 (修改現有)
```http
POST /api/v1/orders
{
  "items": [...],
  "shippingAddressId": "addr_123",
  "note": "請在 5 點前送達"  // 新增
}
```

#### 更新備註 (新增)
```http
PUT /api/v1/orders/{orderId}/note
{
  "note": "改成 6 點送達"
}

Response:
200 OK - 更新成功
400 Bad Request - 訂單已出貨，無法修改
404 Not Found - 訂單不存在
```

### 修改重點

1. **Order.java:15** - 新增欄位
2. **CreateOrderRequest.java:12** - 新增欄位 + 驗證
3. **OrderServiceImpl.java:45** - createOrder 方法處理 note
4. **OrderController.java** - 新增 updateNote endpoint
```

## Step 3: 實作新功能

### Prompt 範例

```markdown
請依照剛才的設計，逐一實作。

先從修改 Order entity 開始：
1. 讀取現有的 @Order.java
2. 新增 note 欄位
3. 確保符合現有的程式碼風格
```

### 後續 Prompt

```markdown
繼續實作：

1. 修改 CreateOrderRequest，新增 note 欄位，
   加入 @Size(max = 500) 驗證

2. 修改 OrderResponse，加入 note 欄位

請逐一生成修改後的程式碼。
```

## Step 4: 生成新類別

### Prompt 範例

```markdown
請建立新的 request DTO：UpdateOrderNoteRequest

要求：
1. 放在 com.example.order.domain.dto.request 套件
2. 使用 @Data, @Builder 等 Lombok 註解
3. note 欄位加入 @NotBlank 和 @Size(max = 500) 驗證
4. 參考 @CreateOrderRequest.java 的風格
```

### 預期輸出

```java
package com.example.order.domain.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderNoteRequest {

    @NotBlank(message = "備註不能為空")
    @Size(max = 500, message = "備註不能超過 500 字")
    private String note;
}
```

## Step 5: 確保一致性

### Prompt 範例

```markdown
請檢查剛才實作的程式碼，確保：

1. 命名符合專案慣例
2. 例外處理方式一致
3. 驗證邏輯位置正確
4. 有適當的日誌記錄
5. 事務處理正確

如果有不一致的地方，請指出並修正。
```

## 功能擴展模式

### 模式 A: 增加新欄位

```
"我需要為 Order 增加一個欄位：期望送達時間 (expectedDeliveryTime)

請分析需要修改哪些檔案，
並依照專案現有模式實作"
```

### 模式 B: 增加新的 API endpoint

```
"我需要新增一個 API：取得用戶的所有訂單統計

GET /api/v1/orders/statistics
回傳：總訂單數、總金額、平均訂單金額

請依照現有的 Controller + Service 模式設計"
```

### 模式 C: 整合新的外部服務

```
"我需要整合物流服務 API，
在訂單出貨時呼叫物流 API 取得追蹤號碼

請參考現有對 PaymentService 的整合方式，
設計 LogisticsService 的架構"
```

## 實作 Checklist

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        新功能實作 Checklist                                  │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  🔍 分析階段                                                                │
│     □ 理解現有架構模式                                                      │
│     □ 識別需要修改的檔案                                                    │
│     □ 設計資料庫變更                                                        │
│     □ 設計 API endpoint                                                    │
│                                                                              │
│  ✏️  實作階段                                                                │
│     □ Entity 修改                                                          │
│     □ DTO 修改/新增                                                        │
│     □ Repository 修改                                                      │
│     □ Service 修改                                                         │
│     □ Controller 修改                                                      │
│                                                                              │
│  ✅ 驗證階段                                                                │
│     □ 程式碼風格一致                                                        │
│     □ 驗證邏輯完整                                                          │
│     □ 例外處理正確                                                          │
│     □ 單元測試撰寫                                                          │
│     □ API 文件更新                                                         │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 重點回顧

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    新功能設計的 AI 輔助流程                                  │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│   1. 讓 AI 先理解架構                                                       │
│      • 提供現有程式碼作為參考                                               │
│      • 讓 AI 總結架構模式                                                  │
│                                                                              │
│   2. 設計階段                                                               │
│      • 明確說明功能需求                                                     │
│      • 要求列出需修改的檔案                                                 │
│      • 設計 API 和 DB schema                                               │
│                                                                              │
│   3. 實作階段                                                               │
│      • 逐步修改，不要一次全部                                               │
│      • 每修改一個檔案就確認風格一致                                         │
│                                                                              │
│   4. 驗證階段                                                               │
│      • 讓 AI 檢查一致性                                                    │
│      • 生成對應的測試                                                       │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 下一步

→ [06-code-review.md](./06-code-review.md)
