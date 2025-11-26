# AI Agent CLI Development Workflow Guide

> 使用 AI Agent CLI 工具 (Claude Code / OpenAI Codex / Gemini CLI) 提升日常開發效率的實戰指南

## 🎯 互動式簡報

**[👉 點此開啟互動式簡報](https://dennisliuck.github.io/how-to-cli-dev/)**

本專案提供一個互動式的單頁網頁簡報，包含：
- 🎨 動態視覺化的核心概念說明
- 🎮 互動式的 Token 計算器與能力測驗
- 📝 CRAFT Prompt 建構器
- 💻 模擬終端機 Demo
- 📋 實用的 Prompt 模板

> 按 `空白鍵` 或 `方向鍵` 切換頁面，按 `ESC` 進入總覽模式，按 `F` 全螢幕

---

## 專案目標

本專案旨在向團隊成員展示如何有效利用 AI Agent CLI 工具來協助日常開發工作，包含：

- **理解現有專案** - 快速掌握 legacy code 與新接手專案
- **線上問題排查** - 從 OpenSearch/Glowroot/Grafana 分析 root cause
- **需求分析與文件撰寫** - 產出高品質技術文件
- **單元測試撰寫** - 提升程式碼覆蓋率
- **新功能設計** - 依循現有架構設計新需求
- **Code Review & Security Review** - 確保程式碼品質與安全性

## 技術棧

```
Backend:  Java 17 / Spring Boot 3.x
Database: MySQL 8.0 / Redis 7.x
Infra:    Kubernetes / Docker
Monitor:  OpenSearch / Glowroot / Grafana
```

## 專案結構

```
how-to-cli-dev/
├── index.html                         # 互動式網頁簡報
├── assets/                            # 網頁資源檔
│   ├── css/custom.css                # 自訂樣式
│   └── js/interactive.js             # 互動功能
├── README.md                          # 本文件
├── docs/                              # 簡報與教學文件
│   ├── presentation/                  # 簡報投影片內容
│   │   ├── 00-overview.md            # 簡報總覽
│   │   ├── 01-introduction.md        # AI Agent CLI 介紹
│   │   ├── 02-core-concepts.md       # 核心概念
│   │   ├── 03-context-provision.md   # 上下文提供技巧
│   │   └── 04-prompting-guide.md     # Prompt 撰寫指南
│   ├── scenarios/                     # 情境式教學
│   │   ├── 01-codebase-understanding.md
│   │   ├── 02-production-debugging.md
│   │   ├── 03-documentation-writing.md
│   │   ├── 04-unit-testing.md
│   │   ├── 05-feature-design.md
│   │   └── 06-code-review.md
│   └── best-practices/               # 最佳實踐
│       └── prompt-patterns.md
├── sample-projects/                   # 範例專案 (模擬電商後台)
│   └── store-api/                    # 店家服務 (Demo 主要範例)
├── demo-scenarios/                    # 實際演示情境
│   └── prod-issue-debugging/         # 線上問題排查範例 Log
├── prompts/                          # Prompt 範本庫
│   ├── codebase/                     # 理解程式碼
│   └── debugging/                    # 除錯相關
├── diagrams/                         # 流程圖與架構圖
│   └── workflows/                    # 工作流程圖
└── cheatsheets/                      # 快速參考卡
    └── claude-code.md
```

## 快速開始

### 線上瀏覽
直接開啟 [互動式簡報](https://dennisliuck.github.io/how-to-cli-dev/) 即可開始學習！

### 本地開發
1. Clone 此專案
2. 開啟 `index.html` 瀏覽互動式簡報
3. 閱讀 `docs/presentation/00-overview.md` 了解詳細內容
4. 依序瀏覽各情境教學
5. 使用 `sample-projects/store-api/` 進行實際操作練習
6. 參考 `prompts/` 目錄中的範本進行 Prompt 練習

## 簡報大綱

| 章節 | 主題 | 時間 |
|------|------|------|
| 1 | AI Agent CLI 工具介紹與比較 | 10 min |
| 2 | 核心概念：Context & Prompt Engineering | 15 min |
| 3 | 情境實戰：理解現有專案 | 15 min |
| 4 | 情境實戰：線上問題排查 | 15 min |
| 5 | 情境實戰：文件與測試撰寫 | 15 min |
| 6 | 情境實戰：Code Review & Security | 10 min |
| 7 | Q&A 與討論 | 10 min |

## 參考資源

- [Claude Code 官方文件](https://docs.anthropic.com/en/docs/claude-code/overview)
- [Claude Code Best Practices](https://www.anthropic.com/engineering/claude-code-best-practices)
- [GitHub - anthropics/claude-code](https://github.com/anthropics/claude-code)

---

## License

MIT License - 歡迎自由使用與分享
