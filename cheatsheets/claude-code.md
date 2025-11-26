# Claude Code Cheatsheet

> 快速參考卡 - 常用指令與技巧

## 基本操作

### 啟動與設定

```bash
# 安裝
npm install -g @anthropic-ai/claude-code

# 設定 API Key
export ANTHROPIC_API_KEY=your-api-key

# 在專案目錄啟動
cd your-project
claude
```

### 常用指令

| 指令 | 說明 |
|------|------|
| `/help` | 查看幫助 |
| `/clear` | 清除對話歷史 |
| `/compact` | 壓縮對話歷史 (保留重點) |
| `Ctrl+C` | 中斷當前操作 |
| `Ctrl+D` | 退出 Claude Code |

## 檔案引用

```bash
# 引用單一檔案
@OrderService.java

# 引用多個檔案
@OrderService.java @OrderController.java

# 引用目錄
@src/main/java/com/example/order/

# 在對話中使用
"請閱讀 @OrderService.java 並分析"
```

## 常用 Prompt 模式

### 理解程式碼

```
請分析 @OrderService.java 這個類別：
1. 主要功能是什麼？
2. 有哪些 public 方法？
3. 依賴哪些其他服務？
4. 有沒有潛在問題？
```

### 問題排查

```
我遇到以下錯誤：

```
[貼上 error log]
```

請幫我：
1. 分析 root cause
2. 找出問題程式碼
3. 提供解決方案
```

### 撰寫測試

```
請為 @OrderService.java 的 createOrder 方法撰寫單元測試：

要求：
- 使用 JUnit 5 + Mockito
- 涵蓋 happy path 和 error cases
- 參考 @UserServiceTest.java 的風格
```

### Code Review

```
請審查 @OrderController.java：

重點檢查：
1. 安全性問題
2. 效能問題
3. 錯誤處理

格式：列出問題、嚴重程度、修改建議
```

### 生成文件

```
請根據 @OrderController.java 生成 API 文件：

格式：
- Markdown
- 包含 endpoint、method、request/response 範例
- 說明錯誤碼
```

## 進階技巧

### 1. 分步驟執行

```
我要重構 OrderService，請分步驟進行：

Step 1: 先分析現有程式碼的問題
[等待回應]

Step 2: 提出重構方案
[等待回應]

Step 3: 開始實作
```

### 2. 指定輸出格式

```
請分析這個類別，用以下格式回答：

## 概述
[1-2 句話]

## 主要方法
| 方法名 | 功能 | 參數 |
|--------|------|------|
| ... | ... | ... |

## 潛在問題
- [ ] 問題 1
- [ ] 問題 2
```

### 3. 角色扮演

```
請以安全專家的角度審查這段程式碼，
特別注意 OWASP Top 10 的安全風險。
```

### 4. 對比分析

```
請比較以下兩種實作方式的優缺點：

方案 A: 使用 synchronized
方案 B: 使用 Redis 分布式鎖

考量：效能、可靠性、複雜度
```

## 專案設定

### .claude/instructions.md

在專案根目錄建立 `.claude/instructions.md`，
提供專案專屬的上下文：

```markdown
# 專案說明

## 技術棧
- Java 17 / Spring Boot 3.2
- MySQL 8.0 / Redis 7.0

## 程式碼規範
- Service 使用 interface + impl
- 使用 Lombok @Slf4j
- 驗證使用 Bean Validation

## 重要規則
- 所有修改需有單元測試
- 使用 @Transactional 管理交易
```

## 常見問題

### Q: Context 太長怎麼辦？

```bash
# 使用 /compact 壓縮對話
/compact

# 或開始新對話，只引用必要檔案
/clear
```

### Q: 如何讓 Claude 修改檔案？

```
請修改 @OrderService.java：
1. 在 createOrder 方法加入 @Transactional
2. 加入參數驗證

請直接修改檔案。
```

### Q: Claude 回應太長怎麼辦？

```
請簡潔回答，重點說明：
1. 問題原因（2-3 句）
2. 解決方案（程式碼即可）
```

## 快捷鍵總覽

```
┌─────────────────────────────────────────┐
│  Ctrl+C  │  中斷當前操作               │
│  Ctrl+D  │  退出 Claude Code           │
│  ↑ / ↓   │  瀏覽對話歷史               │
│  Tab     │  自動補全檔案路徑           │
└─────────────────────────────────────────┘
```

## 最佳實踐

1. **開始前說明背景**
   - 專案類型、技術棧
   - 當前任務目標

2. **引用相關檔案**
   - 使用 @file 引用
   - 不要引用過多無關檔案

3. **分步驟確認**
   - 複雜任務分解執行
   - 每步確認後再繼續

4. **驗證輸出**
   - 審查生成的程式碼
   - 執行測試確認正確性
