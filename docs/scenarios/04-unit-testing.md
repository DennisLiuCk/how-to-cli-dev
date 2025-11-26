# 情境四：單元測試撰寫

> 適用場景：為現有程式碼補寫測試、TDD 開發、提高測試覆蓋率

## 學習目標

完成本情境後，你將能夠：
- 使用 AI 生成符合專案風格的單元測試
- 涵蓋 happy path 和 edge cases
- 使用 Mockito 正確 mock dependencies
- 生成整合測試

## 測試金字塔

```
                     ╱╲
                    ╱  ╲
                   ╱ E2E ╲         少量、昂貴、慢
                  ╱ Tests ╲
                 ╱──────────╲
                ╱ Integration ╲     中等數量
               ╱    Tests      ╲
              ╱────────────────────╲
             ╱     Unit Tests       ╲   大量、便宜、快
            ╱──────────────────────────╲
```

## Step 1: 分析需測試的類別

### Prompt 範例

```markdown
請分析 @OrderService.java 這個類別：

1. 列出所有 public 方法
2. 識別每個方法的 dependencies (需要 mock 的物件)
3. 列出每個方法應該測試的情境：
   - Happy path
   - Error cases
   - Edge cases
4. 估計需要多少個測試案例
```

### 預期 AI 回應

```markdown
## OrderService 測試分析

### 類別概述
OrderService 負責訂單管理，有以下 dependencies：
- OrderRepository
- UserService
- InventoryService
- PaymentService

### 方法分析

#### 1. createOrder(CreateOrderRequest request)

**功能**：建立新訂單

**需要 Mock**：
- userService.getUser()
- inventoryService.checkStock()
- inventoryService.deductStock()
- orderRepository.save()

**測試情境**：
| # | 情境 | 預期結果 |
|---|------|----------|
| 1 | 正常建立訂單 | 回傳新訂單 |
| 2 | 用戶不存在 | 拋出 UserNotFoundException |
| 3 | 庫存不足 | 拋出 InsufficientStockException |
| 4 | 商品不存在 | 拋出 ProductNotFoundException |
| 5 | 空的訂單項目 | 拋出 InvalidOrderException |

#### 2. cancelOrder(Long orderId)

**功能**：取消訂單

**測試情境**：
| # | 情境 | 預期結果 |
|---|------|----------|
| 1 | 正常取消 | 訂單狀態變為 CANCELLED |
| 2 | 訂單不存在 | 拋出 OrderNotFoundException |
| 3 | 已出貨訂單 | 拋出 CannotCancelException |
| 4 | 已取消的訂單 | 拋出 AlreadyCancelledException |

**預估測試案例數**：約 15-20 個
```

## Step 2: 生成測試程式碼

### Prompt 範例

```markdown
請為 OrderService.createOrder() 方法撰寫單元測試。

要求：
1. 使用 JUnit 5 + Mockito
2. 使用 @ExtendWith(MockitoExtension.class)
3. 參考 @UserServiceTest.java 的程式碼風格
4. 測試方法命名：should_預期結果_when_條件
5. 使用 Given-When-Then 結構的註解
6. 涵蓋以下情境：
   - 成功建立訂單
   - 用戶不存在
   - 庫存不足

請生成完整的測試類別。
```

### 預期 AI 輸出

```java
package com.example.order.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserService userService;

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private OrderService orderService;

    private CreateOrderRequest validRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id(1L)
            .email("test@example.com")
            .status(UserStatus.ACTIVE)
            .build();

        validRequest = CreateOrderRequest.builder()
            .userId(1L)
            .items(List.of(
                OrderItem.builder()
                    .productId(100L)
                    .quantity(2)
                    .build()
            ))
            .build();
    }

    @Nested
    @DisplayName("createOrder 方法")
    class CreateOrderTests {

        @Test
        @DisplayName("應該成功建立訂單當所有條件滿足")
        void should_createOrder_when_allConditionsMet() {
            // Given
            given(userService.getUser(1L)).willReturn(testUser);
            given(inventoryService.checkStock(anyList())).willReturn(true);
            given(orderRepository.save(any(Order.class)))
                .willAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setId(1L);
                    return order;
                });

            // When
            Order result = orderService.createOrder(validRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);

            then(inventoryService).should().deductStock(anyList());
            then(orderRepository).should().save(any(Order.class));
        }

        @Test
        @DisplayName("應該拋出例外當用戶不存在")
        void should_throwException_when_userNotFound() {
            // Given
            given(userService.getUser(1L))
                .willThrow(new UserNotFoundException("User not found: 1"));

            // When & Then
            assertThatThrownBy(() -> orderService.createOrder(validRequest))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found");

            then(orderRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("應該拋出例外當庫存不足")
        void should_throwException_when_insufficientStock() {
            // Given
            given(userService.getUser(1L)).willReturn(testUser);
            given(inventoryService.checkStock(anyList())).willReturn(false);

            // When & Then
            assertThatThrownBy(() -> orderService.createOrder(validRequest))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");

            then(orderRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("應該拋出例外當訂單項目為空")
        void should_throwException_when_orderItemsEmpty() {
            // Given
            CreateOrderRequest emptyRequest = CreateOrderRequest.builder()
                .userId(1L)
                .items(List.of())
                .build();

            // When & Then
            assertThatThrownBy(() -> orderService.createOrder(emptyRequest))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("Order items cannot be empty");
        }
    }

    @Nested
    @DisplayName("cancelOrder 方法")
    class CancelOrderTests {

        @Test
        @DisplayName("應該成功取消訂單")
        void should_cancelOrder_when_orderIsPending() {
            // Given
            Order pendingOrder = Order.builder()
                .id(1L)
                .status(OrderStatus.PENDING)
                .build();

            given(orderRepository.findById(1L))
                .willReturn(Optional.of(pendingOrder));

            // When
            orderService.cancelOrder(1L);

            // Then
            assertThat(pendingOrder.getStatus())
                .isEqualTo(OrderStatus.CANCELLED);
            then(orderRepository).should().save(pendingOrder);
        }
    }
}
```

## Step 3: 生成 Edge Case 測試

### Prompt 範例

```markdown
請繼續為 OrderService 補充以下 edge case 的測試：

1. 併發情境：同時多個請求扣減同一商品庫存
2. 邊界值：
   - 訂購數量為 0
   - 訂購數量為負數
   - 超過最大訂購限制 (假設是 99)
3. null 值處理：
   - request 為 null
   - items 為 null

使用相同的程式碼風格。
```

## Step 4: 生成整合測試

### Prompt 範例

```markdown
請為 OrderController 撰寫整合測試。

要求：
1. 使用 @SpringBootTest
2. 使用 @AutoConfigureMockMvc
3. 使用 @Testcontainers 處理 MySQL
4. 測試完整的 REST API 流程
5. 驗證 HTTP status code 和 response body

測試情境：
1. POST /api/orders - 成功建立訂單
2. GET /api/orders/{id} - 成功取得訂單
3. POST /api/orders - 用戶不存在時回傳 404
```

### 預期 AI 輸出

```java
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class OrderControllerIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        // 準備測試資料
        User testUser = User.builder()
            .email("test@example.com")
            .status(UserStatus.ACTIVE)
            .build();
        userRepository.save(testUser);
    }

    @Test
    @DisplayName("POST /api/orders - 成功建立訂單")
    void createOrder_success() throws Exception {
        // Given
        CreateOrderRequest request = CreateOrderRequest.builder()
            .userId(1L)
            .items(List.of(/*...*/))
            .build();

        // When & Then
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.orderId").exists())
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("POST /api/orders - 用戶不存在時回傳 404")
    void createOrder_userNotFound() throws Exception {
        // Given
        CreateOrderRequest request = CreateOrderRequest.builder()
            .userId(9999L)  // 不存在的用戶
            .items(List.of(/*...*/))
            .build();

        // When & Then
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("USER_NOT_FOUND"));
    }
}
```

## 測試生成技巧

### 技巧 1: 提供現有測試範例

```
"請參考 @UserServiceTest.java 的風格撰寫測試，
 特別是：
 - 使用 @Nested 組織測試
 - 使用 @DisplayName 標註中文說明
 - 使用 AssertJ 的 fluent assertions"
```

### 技巧 2: 要求覆蓋率

```
"請確保測試覆蓋以下程式碼路徑：
 - 所有 if-else 分支
 - 所有 exception 處理
 - 循環的邊界條件"
```

### 技巧 3: 要求可執行的測試

```
"請確保：
 1. 測試可以獨立執行，不依賴執行順序
 2. Mock 的設定完整，不會有 NullPointerException
 3. 使用 @BeforeEach 準備共用的測試資料"
```

## 常見問題

### Q: 生成的測試無法編譯怎麼辦？

```
"這個測試無法編譯，錯誤訊息是：
```
cannot find symbol: method builder()
```

請檢查並修正，考慮：
1. 類別是否有 builder
2. import 是否完整
3. 方法簽名是否正確"
```

### Q: 如何測試 private 方法？

```
"createOrder 方法內部呼叫了 calculateTotal 這個 private 方法。
請問應該如何測試？

選項：
1. 透過 public 方法間接測試
2. 將方法改為 package-private
3. 使用 reflection

請給建議並說明理由"
```

## 測試 Checklist

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                          測試撰寫 Checklist                                  │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  □ Happy Path                                                               │
│     正常情況下的預期行為                                                     │
│                                                                              │
│  □ Error Cases                                                              │
│     所有可能拋出的例外                                                       │
│                                                                              │
│  □ Edge Cases                                                               │
│     邊界值、空值、極端情況                                                   │
│                                                                              │
│  □ Dependencies                                                             │
│     所有外部依賴都正確 mock                                                  │
│                                                                              │
│  □ Assertions                                                               │
│     驗證回傳值和副作用                                                       │
│                                                                              │
│  □ Readability                                                              │
│     清楚的命名和註解                                                         │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 重點回顧

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        測試撰寫的 AI 輔助流程                                │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│   📋 分析階段                                                               │
│      • 先讓 AI 分析類別結構                                                │
│      • 識別需要測試的情境                                                   │
│      • 確認需要 mock 的依賴                                                 │
│                                                                              │
│   ✏️  生成階段                                                               │
│      • 提供現有測試作為範例                                                 │
│      • 指定命名和結構規範                                                   │
│      • 分批生成，不要一次全部                                               │
│                                                                              │
│   ✅ 驗證階段                                                               │
│      • 執行測試確認可運行                                                   │
│      • 檢查覆蓋率報告                                                       │
│      • 審查測試邏輯是否正確                                                 │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 下一步

→ [05-feature-design.md](./05-feature-design.md)
