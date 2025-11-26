# 情境六：Code Review & Security Review

> 適用場景：PR Review、安全審查、效能優化建議

## 學習目標

完成本情境後，你將能夠：
- 使用 AI 進行多角度的 code review
- 識別潛在的安全漏洞
- 找出效能問題
- 生成 review 報告

## Code Review 角度

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         Code Review 多角度分析                               │
└─────────────────────────────────────────────────────────────────────────────┘

             ┌─────────────┐
             │  正確性     │
             │ Correctness │
             └──────┬──────┘
                    │
    ┌───────────────┼───────────────┐
    │               │               │
    ▼               ▼               ▼
┌─────────┐   ┌─────────┐   ┌─────────┐
│ 安全性  │   │ 效能    │   │ 可維護性 │
│Security │   │Perform. │   │Maintain.│
└─────────┘   └─────────┘   └─────────┘
    │               │               │
    ▼               ▼               ▼
┌─────────┐   ┌─────────┐   ┌─────────┐
│SQL Inj. │   │N+1 Query│   │命名清晰 │
│XSS      │   │Memory   │   │職責單一 │
│Auth     │   │Index    │   │測試覆蓋 │
└─────────┘   └─────────┘   └─────────┘
```

## Step 1: 一般 Code Review

### Prompt 範例

```markdown
請對以下程式碼進行 code review：

@OrderService.java

Review 角度：
1. 程式碼正確性
2. 錯誤處理是否完整
3. 是否符合 SOLID 原則
4. 命名是否清晰
5. 是否有重複的程式碼

格式：
- 每個問題標註嚴重程度 (Critical/Major/Minor/Suggestion)
- 指出問題所在的行號
- 說明問題原因
- 提供修改建議
```

### 預期 AI 輸出

```markdown
# Code Review Report: OrderService.java

## 總覽
- Critical: 0
- Major: 2
- Minor: 3
- Suggestions: 2

---

## 問題列表

### 🔴 Major #1: 缺少交易管理

**位置**: Line 45-60, `createOrder` 方法

**問題**:
```java
public Order createOrder(CreateOrderRequest request) {
    User user = userService.getUser(request.getUserId());
    inventoryService.deductStock(request.getItems());
    Order order = orderRepository.save(buildOrder(request));
    return order;
}
```

庫存扣減和訂單建立沒有在同一個交易中，
如果 `orderRepository.save` 失敗，庫存已經被扣減但訂單沒有建立。

**建議**:
```java
@Transactional
public Order createOrder(CreateOrderRequest request) {
    // ...
}
```

---

### 🔴 Major #2: 空值檢查不完整

**位置**: Line 78, `getOrderById` 方法

**問題**:
```java
public OrderResponse getOrderById(Long id) {
    Order order = orderRepository.findById(id).get();  // 可能拋出 NoSuchElementException
    return OrderResponse.from(order);
}
```

**建議**:
```java
public OrderResponse getOrderById(Long id) {
    Order order = orderRepository.findById(id)
        .orElseThrow(() -> new OrderNotFoundException("Order not found: " + id));
    return OrderResponse.from(order);
}
```

---

### 🟡 Minor #1: 魔術數字

**位置**: Line 92

**問題**:
```java
if (items.size() > 50) {
    throw new InvalidOrderException("Too many items");
}
```

**建議**:
```java
private static final int MAX_ORDER_ITEMS = 50;

if (items.size() > MAX_ORDER_ITEMS) {
    throw new InvalidOrderException("Order cannot have more than " + MAX_ORDER_ITEMS + " items");
}
```

---

### 💡 Suggestion #1: 使用 Lombok 簡化程式碼

**位置**: Line 15-30

**現有**:
```java
private final OrderRepository orderRepository;
private final UserService userService;
private final InventoryService inventoryService;

public OrderService(OrderRepository orderRepository,
                    UserService userService,
                    InventoryService inventoryService) {
    this.orderRepository = orderRepository;
    this.userService = userService;
    this.inventoryService = inventoryService;
}
```

**建議**:
```java
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final InventoryService inventoryService;
}
```
```

## Step 2: Security Review

### Prompt 範例

```markdown
請以安全專家的角度審查 @OrderController.java

根據 OWASP Top 10 檢查：
1. Injection (SQL, Command, XSS)
2. Broken Authentication
3. Sensitive Data Exposure
4. Broken Access Control
5. Security Misconfiguration
6. Insufficient Logging

特別注意：
- 用戶輸入的處理
- 授權檢查
- 敏感資料處理
- API rate limiting

對於每個發現的問題，提供：
- 問題描述
- 風險等級 (High/Medium/Low)
- 攻擊場景範例
- 修復建議
```

### 預期 AI 輸出

```markdown
# Security Review Report: OrderController.java

## 風險總覽
- 🔴 High: 1
- 🟠 Medium: 2
- 🟡 Low: 1

---

## 🔴 High Risk: Broken Access Control

### 問題
**位置**: Line 52, `getOrderById` 方法

```java
@GetMapping("/{orderId}")
public ResponseEntity<OrderResponse> getOrder(@PathVariable Long orderId) {
    return ResponseEntity.ok(orderService.getOrderById(orderId));
}
```

**問題描述**:
沒有驗證請求者是否有權限查看此訂單。
任何已登入用戶都可以透過修改 orderId 查看他人訂單。

**攻擊場景**:
```
攻擊者登入自己的帳號
已知自己的訂單 ID 是 12345
嘗試請求 GET /api/orders/12346
成功取得其他用戶的訂單資訊
```

**修復建議**:
```java
@GetMapping("/{orderId}")
public ResponseEntity<OrderResponse> getOrder(
        @PathVariable Long orderId,
        @AuthenticationPrincipal UserDetails user) {

    Order order = orderService.getOrderById(orderId);

    // 驗證用戶有權限查看此訂單
    if (!order.getUserId().equals(user.getUserId()) &&
        !user.hasRole("ADMIN")) {
        throw new AccessDeniedException("Cannot access this order");
    }

    return ResponseEntity.ok(OrderResponse.from(order));
}
```

---

## 🟠 Medium Risk: Insufficient Input Validation

### 問題
**位置**: Line 35, `createOrder` 方法

```java
@PostMapping
public ResponseEntity<OrderResponse> create(
        @RequestBody CreateOrderRequest request) {
    // 直接使用 request，沒有驗證
}
```

**問題描述**:
Request body 沒有使用 `@Valid` 註解，
Bean Validation 不會被觸發。

**修復建議**:
```java
@PostMapping
public ResponseEntity<OrderResponse> create(
        @Valid @RequestBody CreateOrderRequest request) {
    // ...
}
```

---

## 🟠 Medium Risk: Missing Rate Limiting

### 問題
沒有對 API 進行 rate limiting，可能遭受暴力攻擊或 DoS。

**建議**:
使用 Spring Cloud Gateway 或 Bucket4j 實作 rate limiting。

```java
@RateLimiter(name = "createOrder", fallbackMethod = "createOrderFallback")
@PostMapping
public ResponseEntity<OrderResponse> create(...) {
    // ...
}
```

---

## 🟡 Low Risk: Sensitive Data in Logs

### 問題
**位置**: Line 48

```java
log.info("Creating order for user: {}", request.toString());
```

可能在日誌中記錄敏感資訊（例如付款資訊）。

**建議**:
```java
log.info("Creating order for user: {}", request.getUserId());
```
```

## Step 3: 效能 Review

### Prompt 範例

```markdown
請從效能角度審查 @OrderService.java

重點檢查：
1. N+1 查詢問題
2. 不必要的資料庫呼叫
3. 可以並行處理的地方
4. 快取使用是否合理
5. 大量資料處理的效率

對於每個問題：
- 說明效能影響
- 提供優化建議
- 附上優化後的程式碼
```

### 預期 AI 輸出

```markdown
# Performance Review: OrderService.java

## 問題列表

### ⚡ Issue #1: N+1 Query Problem

**位置**: Line 85-95, `getUserOrders` 方法

```java
public List<OrderResponse> getUserOrders(Long userId) {
    List<Order> orders = orderRepository.findByUserId(userId);
    return orders.stream()
        .map(order -> {
            // 每個 order 都會查詢一次 items
            List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
            return OrderResponse.from(order, items);
        })
        .collect(Collectors.toList());
}
```

**效能影響**:
如果用戶有 100 個訂單，會執行 1 + 100 = 101 次資料庫查詢。

**優化建議**:
```java
public List<OrderResponse> getUserOrders(Long userId) {
    // 使用 JOIN FETCH 一次查詢所有資料
    List<Order> orders = orderRepository.findByUserIdWithItems(userId);
    return orders.stream()
        .map(OrderResponse::from)
        .collect(Collectors.toList());
}

// Repository
@Query("SELECT o FROM Order o JOIN FETCH o.items WHERE o.userId = :userId")
List<Order> findByUserIdWithItems(@Param("userId") Long userId);
```

---

### ⚡ Issue #2: Sequential API Calls

**位置**: Line 45-55, `createOrder` 方法

```java
// 這些呼叫是順序執行的
User user = userService.getUser(userId);
Store store = storeService.getStore(storeId);
Product product = productService.getProduct(productId);
```

**效能影響**:
如果每個呼叫需要 50ms，總共需要 150ms。

**優化建議**:
```java
// 使用 CompletableFuture 並行執行
CompletableFuture<User> userFuture =
    CompletableFuture.supplyAsync(() -> userService.getUser(userId));
CompletableFuture<Store> storeFuture =
    CompletableFuture.supplyAsync(() -> storeService.getStore(storeId));
CompletableFuture<Product> productFuture =
    CompletableFuture.supplyAsync(() -> productService.getProduct(productId));

CompletableFuture.allOf(userFuture, storeFuture, productFuture).join();

User user = userFuture.get();
Store store = storeFuture.get();
Product product = productFuture.get();
```

**優化效果**:
從 150ms 降低到約 50ms。

---

### ⚡ Issue #3: Missing Cache

**位置**: Line 72, 頻繁查詢商品資訊

```java
Product product = productRepository.findById(productId).get();
```

**優化建議**:
```java
@Cacheable(value = "products", key = "#productId")
public Product getProduct(Long productId) {
    return productRepository.findById(productId)
        .orElseThrow(() -> new ProductNotFoundException(productId));
}
```
```

## Step 4: 生成 Review 總結報告

### Prompt 範例

```markdown
基於剛才的 review，請生成一份總結報告，包含：

1. 總體評估
2. 必須修改的問題 (Critical/High)
3. 建議修改的問題 (Medium/Low)
4. 改善建議
5. Action Items 與優先順序

格式：可供 PR review 使用的 Markdown
```

### 預期輸出

```markdown
# Code Review Summary: Order Service PR #123

## 總體評估

| 類別 | 狀態 |
|------|------|
| 功能正確性 | ⚠️ 需修改 |
| 安全性 | 🔴 有高風險問題 |
| 效能 | ⚠️ 有優化空間 |
| 可維護性 | ✅ 良好 |

**Review 決定**: 🔴 Request Changes

---

## 必須修改 (Blocking)

### 1. [Security] Broken Access Control
- **風險**: 用戶可以查看他人訂單
- **修復**: 加入權限驗證
- **優先級**: P0

### 2. [Bug] 缺少交易管理
- **風險**: 資料不一致
- **修復**: 加入 @Transactional
- **優先級**: P0

---

## 建議修改 (Non-blocking)

### 3. [Performance] N+1 Query
- **影響**: 效能下降
- **修復**: 使用 JOIN FETCH
- **優先級**: P1

### 4. [Security] Input Validation
- **風險**: 可能繞過驗證
- **修復**: 加入 @Valid
- **優先級**: P1

---

## Action Items

- [ ] **P0** 修復 Access Control 問題 (@reviewer)
- [ ] **P0** 加入交易管理 (@author)
- [ ] **P1** 修復 N+1 問題 (@author)
- [ ] **P1** 補充 Input Validation (@author)
- [ ] **P2** 加入 Rate Limiting (@tech-lead)

---

**Reviewer**: @security-team @perf-team
**Date**: 2024-01-15
```

## Review Checklist

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         Code Review Checklist                                │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  🔍 正確性                                                                  │
│     □ 邏輯是否正確                                                          │
│     □ 邊界情況處理                                                          │
│     □ 錯誤處理完整                                                          │
│                                                                              │
│  🔒 安全性                                                                  │
│     □ 輸入驗證                                                              │
│     □ 授權檢查                                                              │
│     □ 敏感資料處理                                                          │
│     □ 日誌安全                                                              │
│                                                                              │
│  ⚡ 效能                                                                    │
│     □ N+1 問題                                                              │
│     □ 快取使用                                                              │
│     □ 並行處理                                                              │
│                                                                              │
│  📖 可維護性                                                                │
│     □ 命名清晰                                                              │
│     □ 職責單一                                                              │
│     □ 測試覆蓋                                                              │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 重點回顧

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                      Code Review 的 AI 輔助流程                              │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│   📋 明確 Review 角度                                                       │
│      • 正確性 / 安全性 / 效能 / 可維護性                                    │
│      • 提供具體的檢查項目                                                   │
│                                                                              │
│   🎭 指定 AI 角色                                                           │
│      • "以安全專家的角度..."                                               │
│      • "以效能工程師的角度..."                                             │
│                                                                              │
│   📝 結構化輸出                                                             │
│      • 嚴重程度分級                                                         │
│      • 問題位置標註                                                         │
│      • 修復建議附程式碼                                                     │
│                                                                              │
│   ⚠️  AI Review 的限制                                                      │
│      • 無法執行程式碼驗證                                                   │
│      • 可能漏掉業務邏輯錯誤                                                 │
│      • 需要人工審查 AI 的建議                                              │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 總結

恭喜完成所有情境的學習！現在你已經掌握了使用 AI Agent CLI 輔助日常開發工作的技巧。

回顧重點：
1. **提供足夠的上下文** - 讓 AI 理解你的專案
2. **結構化的 Prompt** - 明確說明任務和格式
3. **分步驟確認** - 複雜任務分解執行
4. **驗證 AI 輸出** - 永遠審查生成的結果

祝你開發順利！🚀
