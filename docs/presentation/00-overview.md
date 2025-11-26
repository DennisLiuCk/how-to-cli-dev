# AI Agent CLI 開發工作流程 - 簡報總覽

## 簡報目標

讓團隊成員了解如何有效使用 AI Agent CLI 工具來提升日常開發效率，掌握正確的上下文提供方式與 Prompt 撰寫技巧。

## 目標受眾

- 後端開發工程師
- 技術主管
- QA 工程師
- 新進人員

## 前置知識

- 熟悉 Java/Spring Boot 開發
- 了解基本 CLI 操作
- 有 Git 版控經驗

## 簡報流程圖

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        AI Agent CLI 開發工作流程簡報                          │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
        ┌─────────────────────────────┼─────────────────────────────┐
        │                             │                             │
        ▼                             ▼                             ▼
┌───────────────┐           ┌───────────────┐           ┌───────────────┐
│   Part 1      │           │   Part 2      │           │   Part 3      │
│   概念建立     │    ──▶    │   技巧傳授     │    ──▶    │   實戰演練     │
│   (25 min)    │           │   (15 min)    │           │   (40 min)    │
└───────────────┘           └───────────────┘           └───────────────┘
        │                             │                             │
        ▼                             ▼                             ▼
┌───────────────┐           ┌───────────────┐           ┌───────────────┐
│ - 工具介紹     │           │ - Context     │           │ - 理解專案     │
│ - 工具比較     │           │   提供策略    │           │ - 問題排查     │
│ - 核心概念     │           │ - Prompt      │           │ - 文件撰寫     │
│ - 使用場景     │           │   Engineering │           │ - 測試撰寫     │
│               │           │ - 常見陷阱     │           │ - Code Review │
└───────────────┘           └───────────────┘           └───────────────┘
```

## 章節詳細內容

### Part 1: 概念建立 (25 分鐘)

#### 1.1 AI Agent CLI 工具介紹 (10 min)
- 什麼是 AI Agent CLI？Agentic Coding 與傳統 AI 工具的差異
- Claude Code vs OpenAI Codex vs Gemini CLI
- 各工具的特點與適用場景
- 安裝方式：Native Installer vs NPM
- 認證方式：Claude.ai 訂閱 vs API Credits

#### 1.2 核心概念 (15 min)
- AI Agent 的工作原理：收集上下文 → 執行動作 → 驗證結果 → 重複
- Context Window 與 Token 概念
- 為什麼正確的上下文很重要
- Agent 的能力與限制
- 操作模式：Interactive / Auto / Plan Mode

### Part 2: 技巧傳授 (15 分鐘)

#### 2.1 上下文提供策略 (8 min)
- 如何讓 Agent 理解你的專案
- 漸進式上下文提供
- 使用 @file 與 @folder 引用
- CLAUDE.md 專案設定檔的使用
- 善用 /init 指令初始化專案分析

#### 2.2 Prompt Engineering (7 min)
- 結構化 Prompt 寫法 (CRAFT 框架)
- 明確的任務定義
- 輸出格式指定
- 常見錯誤與避免方式
- 自訂 Slash Commands

### Part 3: 實戰演練 (40 分鐘)

Demo 使用 `sample-projects/store-api/` 作為範例專案

#### 3.1 理解現有專案 (10 min)
- Demo: 使用 /init 快速理解 store-api codebase
- 找出核心邏輯與資料流
- 生成架構文件

#### 3.2 線上問題排查 (10 min)
- Demo: 從 OpenSearch log 分析問題
- 追蹤 exception stack trace
- 找出 root cause
- 生成 Post-Mortem 報告

#### 3.3 文件與測試撰寫 (10 min)
- Demo: 根據 Controller 自動生成 API 文件
- Demo: 為 StoreService 生成單元測試

#### 3.4 Code Review (10 min)
- Demo: 安全性審查 (OWASP Top 10)
- Demo: 效能優化建議
- 生成 Review 報告

### Q&A (10 分鐘)

## 準備材料

- [ ] 範例專案程式碼 (sample-projects/store-api/)
- [ ] 線上問題 log 範例 (demo-scenarios/prod-issue-debugging/)
- [ ] Prompt 範本 (prompts/)
- [ ] 投影片視覺化素材 (diagrams/)
- [ ] 快速參考卡 (cheatsheets/)

## 簡報成效指標

簡報結束後，與會者應該能夠：

1. 獨立安裝並設定 AI Agent CLI 工具
2. 正確提供專案上下文給 Agent (包含 CLAUDE.md)
3. 撰寫有效的 Prompt 來完成開發任務
4. 使用 Agent 分析陌生的 codebase
5. 利用 Agent 協助排查線上問題
6. 讓 Agent 生成技術文件與單元測試

## 參考資源

- [Claude Code 官方文件](https://docs.anthropic.com/en/docs/claude-code/overview)
- [Claude Code Best Practices](https://www.anthropic.com/engineering/claude-code-best-practices)
- [CLAUDE.md 使用指南](https://www.claude.com/blog/using-claude-md-files)
