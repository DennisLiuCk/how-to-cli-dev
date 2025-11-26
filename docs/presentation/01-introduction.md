# Part 1: AI Agent CLI 工具介紹

## 什麼是 AI Agent CLI？

AI Agent CLI 是一種在終端機中運行的 AI 助手，與傳統 IDE 插件不同，它能夠：

```
┌──────────────────────────────────────────────────────────────────┐
│                      AI Agent CLI 能力範圍                        │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│   [讀取檔案]        [編輯程式碼]        [搜尋 codebase]           │
│                                                                   │
│   [執行終端指令]    [分析錯誤訊息]      [撰寫文件]                │
│                                                                   │
│   [生成測試]        [重構程式碼]        [Git 工作流程]            │
│                                                                   │
└──────────────────────────────────────────────────────────────────┘
```

### Agentic Coding 與傳統 AI 工具的差異

| 特性 | 傳統 AI 工具 | Agentic Coding 工具 |
|------|-------------|---------------------|
| 程式碼存取 | 僅能分析編輯器中可見的程式碼 | 讀取整個 codebase，理解檔案關係 |
| 執行能力 | 僅提供建議 | 可執行命令驗證修改是否正確 |
| 迭代方式 | 手動複製貼上 | 自動迭代直到測試通過 |
| 工作流程 | 單一回合對話 | 多步驟自主規劃與執行 |

## Claude Code (Anthropic)

Claude Code 是 Anthropic 開發的 agentic coding 工具，直接在終端機中運行。

### 核心特點

```
Claude Code 工作循環：

    收集上下文 ──▶ 執行動作 ──▶ 驗證結果 ──▶ 重複
         │              │              │
         ▼              ▼              ▼
    讀取檔案        編輯程式碼      執行測試
    搜尋程式碼      執行命令        檢查輸出
    分析結構        Git 操作        確認正確
```

### 主要功能

1. **理解整個 codebase** - 不只是單一檔案，而是整個專案結構與依賴關係
2. **執行命令** - 可執行 shell 命令、運行測試、建置專案
3. **Git 整合** - 原生支援 Git 操作，包含 commit、branch、PR 流程
4. **多模態支援** - 可讀取圖片、截圖、設計稿

### 操作模式

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           Claude Code 操作模式                               │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  Interactive Mode (預設)                                                    │
│  ├─ 每次修改前詢問確認                                                      │
│  └─ 適合需要審核的任務                                                      │
│                                                                              │
│  Auto Mode                                                                   │
│  ├─ 自動編輯檔案，不需逐一確認                                              │
│  ├─ 特定 bash 命令仍需確認 (如安裝套件)                                     │
│  └─ 適合明確的任務，可放手讓 Claude 完成                                    │
│                                                                              │
│  Plan Mode                                                                   │
│  ├─ 啟用 extended thinking 進行深度規劃                                     │
│  ├─ 不直接修改程式碼，而是產出完整策略                                      │
│  └─ 適合複雜功能設計或架構決策                                              │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 工具比較

### Claude Code vs OpenAI Codex vs Gemini CLI

| 特性 | Claude Code | OpenAI Codex | Gemini CLI |
|------|-------------|--------------|------------|
| 上下文長度 | 200K tokens | 128K tokens | 1M+ tokens |
| Agentic 能力 | 高 | 中 | 中高 |
| 程式碼品質 | 高 | 高 | 高 |
| 推理能力 | 高 | 高 | 高 |
| 執行命令 | 支援 | 支援 | 支援 |
| 檔案編輯 | 支援 | 支援 | 支援 |
| Git 整合 | 原生支援 | 需設定 | 需設定 |
| 專案設定檔 | CLAUDE.md | - | - |

### 如何選擇

```
                    ┌─────────────────────────────┐
                    │     你的主要使用場景是？     │
                    └──────────────┬──────────────┘
                                   │
           ┌───────────────────────┼───────────────────────┐
           │                       │                       │
           ▼                       ▼                       ▼
    ┌─────────────┐        ┌─────────────┐        ┌─────────────┐
    │ 複雜推理    │        │ 快速生成    │        │ 超長上下文  │
    │ 深度分析    │        │ 程式碼補全  │        │ 多模態處理  │
    │ 安全審查    │        │ API 整合    │        │ 大量文件    │
    └──────┬──────┘        └──────┬──────┘        └──────┬──────┘
           │                       │                       │
           ▼                       ▼                       ▼
    ┌─────────────┐        ┌─────────────┐        ┌─────────────┐
    │ Claude Code │        │ OpenAI Codex│        │ Gemini CLI  │
    └─────────────┘        └─────────────┘        └─────────────┘
```

### 建議策略

對於 Java/Spring Boot 電商後台開發團隊，建議：

```
主力工具：Claude Code
├─ 日常開發任務
├─ Code Review
├─ 複雜問題排查
└─ 架構討論

輔助工具：Gemini CLI
├─ 需要超長上下文的任務
├─ 處理設計稿與截圖
└─ 大量文件分析
```

## 安裝與設定

### 安裝方式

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

### 認證方式

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                            認證選項                                          │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  選項 A: Claude.ai 訂閱 (Pro / Max)                                         │
│  ├─ 同一訂閱涵蓋 Claude 網頁版與 Claude Code                                │
│  └─ 適合個人開發者                                                          │
│                                                                              │
│  選項 B: Claude Console API                                                 │
│  ├─ 使用預付費 credits                                                      │
│  └─ 適合團隊或企業使用                                                      │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 基本操作

```bash
# 進入專案目錄
cd your-project

# 啟動 Claude Code
claude

# 初始化專案 (生成 CLAUDE.md)
claude init

# 常用指令
/help          # 查看幫助
/clear         # 清除對話歷史
/compact       # 壓縮對話歷史
/init          # 初始化專案分析
/bug           # 回報問題
Ctrl+C         # 中斷當前操作
Esc Esc        # 啟動 Rewind 功能
```

### CLAUDE.md 專案設定檔

Claude Code 會自動讀取專案中的 `CLAUDE.md` 檔案作為持久化上下文：

```markdown
# CLAUDE.md 範例

## 專案概述
電商後台店家服務 (store-api)

## 技術棧
- Java 17 / Spring Boot 3.2
- MySQL 8.0 / Redis 7.0
- Kubernetes 部署

## 程式碼規範
- Service 使用 interface + impl 分離
- 使用 Lombok @Slf4j 記錄日誌
- 所有 public API 需有單元測試

## 建置與測試
- 建置: ./mvnw clean package
- 測試: ./mvnw test
- 啟動: ./mvnw spring-boot:run
```

### 自訂 Slash Commands

在 `.claude/commands/` 目錄中建立 Markdown 檔案，即可建立專案專屬指令：

```
.claude/commands/
├── fix-issue.md      →  /project:fix-issue
├── review-pr.md      →  /project:review-pr
└── generate-test.md  →  /project:generate-test
```

## 下一步

接下來我們將深入探討核心概念，了解如何讓 AI Agent 真正理解你的專案。

→ [02-core-concepts.md](./02-core-concepts.md)
