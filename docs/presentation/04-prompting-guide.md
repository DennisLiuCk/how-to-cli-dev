# Part 4: Prompt 撰寫指南

## Prompt 的結構化框架

### CRAFT 框架

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                            CRAFT 框架                                        │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│   C - Context (背景)                                                         │
│       提供專案背景、技術棧、當前狀況                                         │
│                                                                              │
│   R - Role (角色)                                                            │
│       指定 AI 應該扮演的角色或專業領域                                       │
│                                                                              │
│   A - Action (行動)                                                          │
│       明確說明要執行的任務                                                   │
│                                                                              │
│   F - Format (格式)                                                          │
│       指定輸出的格式和結構                                                   │
│                                                                              │
│   T - Target (目標)                                                          │
│       說明最終要達成的目標                                                   │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 範例：使用 CRAFT 框架

```markdown
❌ 不好的 Prompt：
"幫我寫個測試"

✅ 好的 Prompt (使用 CRAFT)：

**Context**:
這是 order-api 專案中的 OrderService 類別，負責處理訂單建立邏輯。
專案使用 JUnit 5 + Mockito 進行測試。

**Role**:
請以資深 Java 測試工程師的角度來撰寫測試。

**Action**:
為 OrderService.createOrder() 方法撰寫單元測試，需涵蓋：
- 正常建立訂單的 happy path
- 庫存不足時拋出例外
- 用戶不存在時拋出例外

**Format**:
請按照專案現有的測試風格 (參考 @UserServiceTest.java)，
使用 Given-When-Then 註解結構。

**Target**:
測試需能正確驗證 createOrder 的核心邏輯，
程式碼覆蓋率達到該方法的主要分支。
```

## 常見任務的 Prompt 範本

### 1. 理解程式碼

```markdown
## 理解整個專案

"這是一個新接手的專案，請幫我：

1. 閱讀 README.md 和 pom.xml 了解基本資訊
2. 分析專案的目錄結構
3. 識別核心業務邏輯所在的類別
4. 畫出主要的類別關係圖
5. 總結這個專案的主要功能"

---

## 理解特定功能

"請分析 @OrderService.java 中的 createOrder 方法：

1. 這個方法的主要功能是什麼？
2. 呼叫了哪些外部服務或 repository？
3. 有哪些例外處理？
4. 資料流是如何運作的？
5. 有沒有潛在的問題或可以優化的地方？"
```

### 2. 問題排查

```markdown
## 根據 Error Log 排查

"我在 OpenSearch 中發現以下錯誤 log：

```
2024-01-15 10:23:45.123 ERROR [order-api,trace-id=abc123]
c.e.order.service.OrderService - Failed to create order
org.springframework.dao.DataIntegrityViolationException:
could not execute statement [Duplicate entry '12345' for key 'PRIMARY']
    at c.e.order.service.OrderService.createOrder(OrderService.java:87)
    at c.e.order.controller.OrderController.create(OrderController.java:42)
```

請幫我：
1. 分析這個錯誤的 root cause
2. 追蹤 OrderService:87 附近的程式碼
3. 解釋為什麼會產生 duplicate entry
4. 提出解決方案"

---

## 根據用戶回報排查

"PM 回報：用戶在結帳時偶爾會看到『系統錯誤，請稍後再試』

已知資訊：
- 發生頻率：約 1-2%
- 時間分布：尖峰時段較多
- 用戶類型：都是 VIP 用戶

請幫我：
1. 在 codebase 中找到結帳相關的錯誤處理
2. 分析可能導致這個問題的原因
3. 列出需要檢查的 metrics 和 log"
```

### 3. 文件撰寫

```markdown
## API 文件

"請根據 @OrderController.java 生成 API 文件：

格式要求：
- 使用 Markdown 格式
- 包含 endpoint、HTTP method、request/response 範例
- 說明可能的錯誤碼
- 符合 RESTful 風格

請參考 @docs/api/user-api.md 的文件風格"

---

## 架構文件

"請分析 order-api 專案的架構，生成一份架構文件：

需包含：
1. 系統概述
2. 技術棧說明
3. 模組關係圖 (使用 Mermaid 語法)
4. 資料流說明
5. 與其他服務的互動方式"
```

### 4. 測試撰寫

```markdown
## 單元測試

"請為 @InventoryService.java 撰寫單元測試：

要求：
1. 使用 JUnit 5 + Mockito
2. 參考 @OrderServiceTest.java 的風格
3. 覆蓋以下場景：
   - 正常扣減庫存
   - 庫存不足時拋出 InsufficientStockException
   - 商品不存在時拋出 ProductNotFoundException
   - 併發扣減的處理

命名規範：
- 測試方法使用 should_預期結果_when_條件 格式"

---

## 整合測試

"請為 OrderController 撰寫整合測試：

要求：
1. 使用 @SpringBootTest + @AutoConfigureMockMvc
2. 使用 @Testcontainers 處理 MySQL
3. 測試完整的訂單建立流程
4. 驗證 response body 和 status code"
```

### 5. Code Review

```markdown
## 安全審查

"請以安全專家的角度審查 @OrderController.java：

檢查項目：
1. SQL Injection 風險
2. 輸入驗證是否完整
3. 授權檢查是否正確
4. 敏感資料是否有適當處理
5. API rate limiting 是否存在

請按照 OWASP Top 10 的標準進行審查"

---

## 效能審查

"請分析 @OrderService.java 的效能問題：

重點檢查：
1. N+1 查詢問題
2. 不必要的資料庫呼叫
3. 可以並行處理但沒有並行的地方
4. 快取使用是否合理
5. 大量資料處理的效率

請提供具體的優化建議和程式碼範例"
```

## Prompt 撰寫原則

### 1. 明確性 (Be Specific)

```
❌ "改善這段程式碼"
✅ "這段程式碼有 N+1 查詢問題，請用 JOIN FETCH 重構"

❌ "加個功能"
✅ "新增一個 API endpoint: GET /api/orders/{id}/status，
    回傳訂單狀態和預計送達時間"
```

### 2. 可執行性 (Actionable)

```
❌ "這個架構好嗎？"
✅ "請分析這個架構在以下方面的優缺點：
    1. 可擴展性
    2. 維護性
    3. 效能
    並提供具體的改善建議"
```

### 3. 分步驟 (Step by Step)

```
複雜任務應分解：

"請幫我重構 OrderService：

Step 1: 先分析現有程式碼，列出問題點
Step 2: 等我確認後，提出重構方案
Step 3: 我批准後，再進行實際修改
Step 4: 最後更新相關的測試"
```

### 4. 提供約束 (Constraints)

```
"請在以下限制下完成任務：

- 不能修改現有的 public API 介面
- 必須向後相容舊版本的請求格式
- 不能新增額外的 dependency
- 處理時間需在 200ms 內"
```

## 常見錯誤與避免方式

### ❌ 錯誤 1：問題太廣泛

```
❌ "這個專案有什麼問題嗎？"

✅ "請從以下角度審查 OrderService：
    - 錯誤處理是否完整
    - 是否有效能瓶頸
    - 程式碼是否符合 SOLID 原則"
```

### ❌ 錯誤 2：缺乏上下文

```
❌ "getUserById 這個方法怎麼修改？"

✅ "在 UserService.java:45 的 getUserById 方法，
    當 userId 為 null 時會拋出 NullPointerException。
    請加入適當的空值檢查，並回傳 Optional<User>"
```

### ❌ 錯誤 3：一次要求太多

```
❌ "幫我重構整個專案，加入測試，更新文件，
    然後部署到 production"

✅ "讓我們分步驟處理：
    首先，請分析 OrderService 需要重構的地方"
```

### ❌ 錯誤 4：沒有驗證意識

```
❌ [直接採用 AI 生成的程式碼]

✅ "請生成程式碼後，也說明：
    1. 如何測試這段程式碼
    2. 有什麼潛在風險
    3. 邊界情況如何處理"
```

## Prompt 技巧總結

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                          Prompt 技巧速查表                                   │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  📍 開始時                                                                   │
│     • 說明專案背景和技術棧                                                   │
│     • 引用相關檔案 (@file)                                                  │
│     • 明確說明要解決的問題                                                   │
│                                                                              │
│  📋 過程中                                                                   │
│     • 分步驟確認，不要一次要求太多                                           │
│     • 提供反饋讓 AI 調整                                                    │
│     • 對於重要決策，要求 AI 說明理由                                        │
│                                                                              │
│  ✅ 結束時                                                                   │
│     • 要求總結做了什麼修改                                                   │
│     • 詢問潛在風險和注意事項                                                 │
│     • 確認測試方式                                                          │
│                                                                              │
│  💡 進階技巧                                                                 │
│     • 請 AI 扮演特定角色 (安全專家、效能工程師)                              │
│     • 提供範例說明預期格式                                                   │
│     • 設定明確的約束條件                                                     │
│     • 要求 AI 先分析再執行                                                  │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 下一步

現在讓我們進入實戰演練，看看如何在真實場景中應用這些技巧。

→ [../scenarios/01-codebase-understanding.md](../scenarios/01-codebase-understanding.md)
