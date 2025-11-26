# Claude Code Cheatsheet

> 快速參考卡 - 常用指令與技巧

## 安裝

```bash
# 方式一：Native Installer (推薦，不需要 Node.js)
# macOS / Linux
curl -fsSL https://claude.ai/install.sh | bash

# macOS (Homebrew)
brew install --cask claude-code

# Windows (PowerShell)
irm https://claude.ai/install.ps1 | iex

# 方式二：NPM (需要 Node.js 18+)
npm install -g @anthropic-ai/claude-code
```

## 基本操作

```bash
# 進入專案目錄並啟動
cd your-project
claude

# 初始化專案 (生成 CLAUDE.md)
claude init

# 設定查看
claude config list
claude config get <key>
claude config set <key> <value>
```

## 常用指令

| 指令 | 說明 |
|------|------|
| `/help` | 查看幫助 |
| `/init` | 初始化專案分析，生成 CLAUDE.md |
| `/clear` | 清除對話歷史 |
| `/compact` | 壓縮對話歷史 (保留重點) |
| `/rewind` | 回溯到先前的狀態 (雙擊 Esc 也可) |
| `/bug` | 回報問題 |
| `Ctrl+C` | 中斷當前操作 |
| `Ctrl+D` | 退出 Claude Code |

## 操作模式

| 模式 | 說明 | 適用場景 |
|------|------|----------|
| Interactive | 每次修改前詢問確認 (預設) | 需要審核的任務 |
| Auto | 自動編輯檔案，不需逐一確認 | 明確的任務 |
| Plan | 深度規劃，不直接修改 | 複雜功能設計 |

## 檔案引用

```bash
# 引用單一檔案
@StoreService.java

# 引用多個檔案
@StoreService.java @StoreController.java

# 引用目錄
@src/main/java/com/example/store/

# 在對話中使用
"請閱讀 @StoreService.java 並分析"
```

## CLAUDE.md 專案設定

Claude Code 自動讀取 CLAUDE.md 作為持久化上下文：

```markdown
# CLAUDE.md 範例

## 專案概述
電商後台店家服務 (store-api)

## 技術棧
- Java 17 / Spring Boot 3.2
- MySQL 8.0 / Redis 7.0

## 程式碼規範
- Service 使用 interface + impl 分離
- 使用 Lombok @Slf4j 記錄日誌
- 所有 public API 需有單元測試

## 建置與測試
- 建置: ./mvnw clean package
- 測試: ./mvnw test
```

### CLAUDE.md 層級

Claude Code 依序讀取：
1. `~/.claude/CLAUDE.md` (全域設定)
2. 專案根目錄 `CLAUDE.md`
3. 子目錄 `CLAUDE.md` (更具體的設定)

## 自訂 Slash Commands

在 `.claude/commands/` 建立 Markdown 檔案：

```
.claude/commands/
├── fix-issue.md      ->  /project:fix-issue
├── review-pr.md      ->  /project:review-pr
└── generate-test.md  ->  /project:generate-test
```

## 常用 Prompt 模式

### 理解程式碼

```
請分析 @StoreService.java 這個類別：
1. 主要功能是什麼？
2. 有哪些 public 方法？
3. 依賴哪些其他服務？
4. 有沒有潛在問題？
```

### 問題排查

```
我遇到以下錯誤：

[貼上 error log]

請幫我：
1. 分析 root cause
2. 找出問題程式碼
3. 提供解決方案
```

### 撰寫測試

```
請為 @StoreService.java 的 createStore 方法撰寫單元測試：

要求：
- 使用 JUnit 5 + Mockito
- 涵蓋 happy path 和 error cases
- 參考 @UserServiceTest.java 的風格
```

### Code Review

```
請審查 @StoreController.java：

重點檢查：
1. 安全性問題 (OWASP Top 10)
2. 效能問題
3. 錯誤處理

格式：列出問題、嚴重程度、修改建議
```

### 生成文件

```
請根據 @StoreController.java 生成 API 文件：

格式：
- Markdown
- 包含 endpoint、method、request/response 範例
- 說明錯誤碼
```

## 進階技巧

### 1. 分步驟執行

```
我要重構 StoreService，請分步驟進行：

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

## 潛在問題
- [ ] 問題 1
- [ ] 問題 2
```

### 3. 角色扮演

```
請以安全專家的角度審查這段程式碼，
特別注意 OWASP Top 10 的安全風險。
```

### 4. 使用 Rewind 回溯

當需要撤銷修改或嘗試不同方案時：
- 雙擊 `Esc` 鍵
- 或輸入 `/rewind`
- 選擇要回溯的時間點

## 快捷鍵總覽

```
┌─────────────────────────────────────────┐
│  Ctrl+C    │  中斷當前操作              │
│  Ctrl+D    │  退出 Claude Code          │
│  Esc Esc   │  啟動 Rewind               │
│  ↑ / ↓     │  瀏覽對話歷史              │
│  Tab       │  自動補全檔案路徑          │
└─────────────────────────────────────────┘
```

## 最佳實踐

1. **使用 CLAUDE.md**
   - 執行 `/init` 生成初始設定
   - 根據團隊需求調整內容
   - 提交到版本控制共享給團隊

2. **善用 /compact**
   - Context 過長時使用
   - 保留重點，釋放空間

3. **分步驟確認**
   - 複雜任務分解執行
   - 每步確認後再繼續

4. **驗證輸出**
   - 審查生成的程式碼
   - 執行測試確認正確性

## 常見問題

### Context 太長怎麼辦？

```bash
# 使用 /compact 壓縮對話
/compact

# 或開始新對話，只引用必要檔案
/clear
```

### 如何讓 Claude 自動完成任務？

切換到 Auto Mode，Claude 會自動編輯檔案而不需逐一確認。
特定命令 (如安裝套件) 仍會詢問。

### Claude 回應太長怎麼辦？

```
請簡潔回答，重點說明：
1. 問題原因 (2-3 句)
2. 解決方案 (程式碼即可)
```
