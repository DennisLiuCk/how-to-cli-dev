/**
 * Interactive functions for AI Agent CLI Presentation
 */

// Tool details data
const toolDetails = {
    claude: {
        name: 'Claude Code',
        description: 'Anthropic 官方推出的 AI 編程助手，具有強大的程式碼理解與生成能力。',
        features: [
            '200K token context window',
            '直接讀寫檔案系統',
            '執行終端指令',
            'CLAUDE.md 專案設定支援',
            '多檔案編輯能力'
        ],
        bestFor: '最適合：日常開發、程式碼審查、文件撰寫'
    },
    codex: {
        name: 'OpenAI Codex CLI',
        description: 'OpenAI 的命令列編程工具，基於 GPT 模型。',
        features: [
            '128K token context window',
            '支援多種程式語言',
            '程式碼補全功能',
            'API 整合能力'
        ],
        bestFor: '最適合：快速程式碼生成、API 整合開發'
    },
    gemini: {
        name: 'Gemini CLI',
        description: 'Google 的 AI 編程助手，擁有超大 context window。',
        features: [
            '1M token context window',
            '多模態輸入支援',
            'Google 服務整合',
            '即時搜尋能力'
        ],
        bestFor: '最適合：大型專案分析、需要搜尋最新資訊'
    }
};

// Show tool details
function showToolDetails(tool) {
    const panel = document.getElementById('tool-details');
    const data = toolDetails[tool];

    if (!data) return;

    panel.innerHTML = `
        <h4>${data.name}</h4>
        <p>${data.description}</p>
        <ul>
            ${data.features.map(f => `<li>${f}</li>`).join('')}
        </ul>
        <p><strong>${data.bestFor}</strong></p>
    `;
    panel.classList.add('active');
}

// Workflow animation
let workflowAnimating = false;
function animateWorkflow() {
    if (workflowAnimating) return;
    workflowAnimating = true;

    const steps = ['step1', 'step2', 'step3'];
    let currentStep = 0;

    // Reset all steps
    steps.forEach(id => {
        document.getElementById(id).classList.remove('active');
    });

    function animateNextStep() {
        if (currentStep > 0) {
            document.getElementById(steps[currentStep - 1]).classList.remove('active');
        }

        if (currentStep < steps.length) {
            document.getElementById(steps[currentStep]).classList.add('active');
            currentStep++;
            setTimeout(animateNextStep, 1000);
        } else {
            // Loop back animation
            setTimeout(() => {
                document.getElementById(steps[steps.length - 1]).classList.remove('active');
                currentStep = 0;
                workflowAnimating = false;
            }, 1000);
        }
    }

    animateNextStep();
}

// Token calculator
function calculateTokens() {
    const input = document.getElementById('tokenInput').value;
    const tokenCount = document.getElementById('tokenCount');
    const memoryFill = document.getElementById('memoryFill');

    // Rough estimation: ~4 chars per token for English, ~1.5 chars per Chinese character
    let tokens = 0;
    for (let char of input) {
        if (/[\u4e00-\u9fff]/.test(char)) {
            tokens += 0.7; // Chinese characters use more tokens
        } else {
            tokens += 0.25; // English roughly 4 chars per token
        }
    }
    tokens = Math.ceil(tokens);

    tokenCount.textContent = tokens;

    // Update memory bar
    const percentage = Math.min((tokens / 200000) * 100, 100);
    memoryFill.style.width = percentage + '%';
    memoryFill.querySelector('.memory-text').textContent = `${tokens.toLocaleString()} / 200K tokens`;
}

// Quiz functionality
const quizQuestions = [
    { question: '讀取並分析整個專案的程式碼', answer: true, explanation: '✅ AI Agent 可以讀取專案中的所有檔案並進行分析。' },
    { question: '直接在你的電腦上執行終端指令', answer: true, explanation: '✅ AI Agent 可以執行 shell 指令，如 git、npm、make 等。' },
    { question: '連上網路搜尋最新的技術資訊', answer: false, explanation: '❌ 大多數 AI Agent CLI 工具無法直接上網搜尋（除非有特殊配置）。' },
    { question: '記住你上週的對話內容', answer: false, explanation: '❌ 每次新對話都是獨立的，AI 不會記住之前的對話。' },
    { question: '同時編輯多個檔案', answer: true, explanation: '✅ AI Agent 可以一次性修改多個相關檔案。' },
    { question: '理解你的專案架構和設計模式', answer: true, explanation: '✅ 透過 CLAUDE.md 和程式碼分析，AI 可以理解專案架構。' },
    { question: '自動修復所有的 bug', answer: false, explanation: '❌ AI 需要足夠的上下文和明確的問題描述才能協助修復 bug。' },
    { question: '產生單元測試程式碼', answer: true, explanation: '✅ AI Agent 擅長根據現有程式碼生成對應的測試。' }
];

let currentQuizIndex = 0;

function checkAnswer(userAnswer) {
    const feedback = document.getElementById('quizFeedback');
    const nextBtn = document.getElementById('nextQuizBtn');
    const currentQuestion = quizQuestions[currentQuizIndex];

    if (userAnswer === currentQuestion.answer) {
        feedback.className = 'quiz-feedback correct';
        feedback.textContent = currentQuestion.explanation;
    } else {
        feedback.className = 'quiz-feedback wrong';
        feedback.textContent = currentQuestion.explanation;
    }

    nextBtn.style.display = 'inline-block';
}

function nextQuestion() {
    currentQuizIndex = (currentQuizIndex + 1) % quizQuestions.length;

    const questionEl = document.getElementById('quizQuestion');
    const feedback = document.getElementById('quizFeedback');
    const nextBtn = document.getElementById('nextQuizBtn');

    questionEl.textContent = quizQuestions[currentQuizIndex].question;
    feedback.className = 'quiz-feedback';
    feedback.textContent = '';
    nextBtn.style.display = 'none';
}

// Checklist functionality
function toggleCheck(element) {
    element.classList.toggle('checked');
    const checkbox = element.querySelector('.checkbox');
    checkbox.textContent = element.classList.contains('checked') ? '☑' : '☐';
    updateChecklistProgress();
}

function updateChecklistProgress() {
    const items = document.querySelectorAll('.checklist-item');
    const checked = document.querySelectorAll('.checklist-item.checked');
    const progressFill = document.getElementById('checklistProgress');
    const progressText = document.getElementById('checklistText');

    const percentage = (checked.length / items.length) * 100;
    progressFill.style.width = percentage + '%';
    progressText.textContent = `${checked.length}/${items.length} 完成`;
}

// File reference demo
document.addEventListener('DOMContentLoaded', function() {
    const fileRefInput = document.getElementById('fileRefInput');
    if (fileRefInput) {
        fileRefInput.addEventListener('input', function() {
            const result = document.getElementById('fileRefResult');
            const path = this.value.trim();

            if (!path) {
                result.textContent = '';
                return;
            }

            // Generate the file reference syntax
            if (path.includes('/')) {
                result.innerHTML = `<code>@file:${path}</code><br><small>這會將檔案內容加入到 context 中</small>`;
            } else {
                result.innerHTML = `<code>@file:src/main/java/${path}</code><br><small>提示：輸入完整路徑以獲得更精確的引用</small>`;
            }
        });
    }
});

// Prompt builder
function buildPrompt() {
    const c = document.getElementById('craftC').value || '[背景資訊]';
    const r = document.getElementById('craftR').value || '[角色定義]';
    const a = document.getElementById('craftA').value || '[具體動作]';
    const f = document.getElementById('craftF').value || '[輸出格式]';
    const t = document.getElementById('craftT').value || '[目標對象]';

    const prompt = `${c}

${r}

${a}

請${f}，${t}。`;

    document.getElementById('builtPrompt').textContent = prompt;
}

// Template content
const templates = {
    understand: `## 理解程式碼模板

請幫我理解 @file:{{檔案路徑}} 的程式碼：

1. 這個類別/函式的主要職責是什麼？
2. 它依賴哪些其他元件？
3. 資料流程是如何運作的？
4. 有哪些需要注意的邊界條件？

請以架構圖或流程圖輔助說明。`,

    debug: `## 除錯問題模板

我在 @file:{{檔案路徑}} 遇到以下問題：

**錯誤訊息：**
\`\`\`
{{貼上錯誤訊息}}
\`\`\`

**重現步驟：**
1. {{步驟一}}
2. {{步驟二}}

**預期行為：** {{描述預期結果}}
**實際行為：** {{描述實際結果}}

請分析根本原因並提供修復方案。`,

    test: `## 撰寫測試模板

請為 @file:{{檔案路徑}} 撰寫單元測試：

**測試目標：**
- {{類別/方法名稱}}

**測試框架：** JUnit 5 + Mockito

**要求：**
1. 覆蓋正常流程
2. 覆蓋邊界條件
3. 覆蓋異常情況
4. 遵循 AAA 模式 (Arrange-Act-Assert)

參考現有測試風格：@folder:src/test`,

    review: `## 程式碼審查模板

請審查 @file:{{檔案路徑}} 的程式碼：

**審查重點：**
1. 程式碼品質與可讀性
2. 潛在的效能問題
3. 安全性漏洞（SQL Injection, XSS 等）
4. 是否符合 SOLID 原則
5. 錯誤處理是否完善

**輸出格式：**
- 問題嚴重度（Critical/Major/Minor）
- 問題位置（行號）
- 問題描述
- 建議修改方式`
};

function showTemplate(type) {
    // Update active tab
    document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    event.target.classList.add('active');

    // Update content
    document.getElementById('templateCode').textContent = templates[type];

    // Re-highlight
    if (window.hljs) {
        hljs.highlightElement(document.getElementById('templateCode'));
    }
}

function copyTemplate() {
    const code = document.getElementById('templateCode').textContent;
    navigator.clipboard.writeText(code).then(() => {
        const btn = document.querySelector('.copy-btn');
        const originalText = btn.textContent;
        btn.textContent = '✅ 已複製！';
        setTimeout(() => {
            btn.textContent = originalText;
        }, 2000);
    });
}

// Scenario data
const scenarios = {
    1: {
        title: '🔍 程式碼理解工作流程',
        steps: [
            { title: '開始探索', prompt: '"請概述這個專案的整體架構和主要模組"' },
            { title: '深入核心', prompt: '"@folder:src/main 請分析核心業務邏輯"' },
            { title: '追蹤資料流', prompt: '"從 API 進入點到資料庫，追蹤訂單建立的流程"' },
            { title: '產生文件', prompt: '"根據分析結果，產生架構文件"' }
        ]
    },
    2: {
        title: '🐛 生產除錯工作流程',
        steps: [
            { title: '提供錯誤日誌', prompt: '"這是生產環境的錯誤日誌：[貼上日誌]"' },
            { title: '定位問題', prompt: '"請分析 stack trace 並找出問題發生的程式碼位置"' },
            { title: '追蹤根因', prompt: '"@file:StoreService.java 為什麼會在這裡拋出 NPE？"' },
            { title: '驗證修復', prompt: '"請幫我寫一個測試來驗證這個修復"' }
        ]
    },
    3: {
        title: '📖 文件撰寫工作流程',
        steps: [
            { title: '分析程式碼', prompt: '"請分析 @folder:src/main/java 的所有公開 API"' },
            { title: '產生 API 文件', prompt: '"為每個 REST endpoint 產生 OpenAPI 規格文件"' },
            { title: '撰寫使用範例', prompt: '"為每個 API 提供 curl 指令範例"' },
            { title: '整理架構文件', prompt: '"產生系統架構圖和元件關係說明"' }
        ]
    },
    4: {
        title: '🧪 單元測試工作流程',
        steps: [
            { title: '檢視現有覆蓋率', prompt: '"分析目前的測試覆蓋率，找出未覆蓋的程式碼"' },
            { title: '產生測試案例', prompt: '"為 @file:StoreService.java 的 createStore 方法寫測試"' },
            { title: '補充邊界測試', prompt: '"補充異常情況和邊界條件的測試案例"' },
            { title: '執行並驗證', prompt: '"執行測試並確保全部通過"' }
        ]
    },
    5: {
        title: '🏗️ 功能設計工作流程',
        steps: [
            { title: '理解需求', prompt: '"我需要新增店家評分功能，請分析現有架構"' },
            { title: '設計方案', prompt: '"基於現有架構，設計評分功能的實作方案"' },
            { title: '產生程式碼', prompt: '"根據設計方案，產生 Entity, Repository, Service, Controller"' },
            { title: '補充測試', prompt: '"為新功能產生完整的單元測試"' }
        ]
    },
    6: {
        title: '🔐 程式碼審查工作流程',
        steps: [
            { title: '品質審查', prompt: '"審查 @file:StoreController.java 的程式碼品質"' },
            { title: '安全掃描', prompt: '"檢查是否有 SQL Injection, XSS 等安全漏洞"' },
            { title: '效能分析', prompt: '"分析是否有 N+1 查詢或其他效能問題"' },
            { title: '產生報告', prompt: '"彙整審查結果，產生程式碼審查報告"' }
        ]
    }
};

function showScenario(num) {
    const scenario = scenarios[num];
    if (!scenario) return;

    document.getElementById('scenarioTitle').textContent = scenario.title;

    const stepsHtml = scenario.steps.map((step, index) => `
        <div class="workflow-step">
            <div class="step-number">${index + 1}</div>
            <div class="step-content">
                <h4>${step.title}</h4>
                <p>${step.prompt}</p>
            </div>
        </div>
    `).join('');

    document.getElementById('scenarioSteps').innerHTML = stepsHtml;

    // Navigate to the detail slide
    Reveal.next();
}

// Terminal demo
const demoResponses = {
    explain: [
        { type: 'prompt', text: '> 請解釋 StoreService.java 的主要功能' },
        { type: 'thinking', text: '正在分析 StoreService.java...' },
        { type: 'response', text: `📄 StoreService.java 分析結果：

這是店家管理的核心服務類別，主要功能包括：

1. **createStore()** - 建立新店家
   - 驗證店家資料
   - 設定初始狀態為 PENDING_REVIEW

2. **updateStore()** - 更新店家資訊
   - 檢查店家是否存在
   - 更新允許修改的欄位

3. **updateStatus()** - 狀態流轉
   - 實作狀態機：PENDING → ACTIVE → SUSPENDED → CLOSED` }
    ],
    debug: [
        { type: 'prompt', text: '> 分析這個 NullPointerException 的原因' },
        { type: 'thinking', text: '正在分析錯誤堆疊...' },
        { type: 'response', text: `🐛 問題分析：

**根本原因：** 在 StoreService.java:45 行
store.getOwner().getName() 沒有做 null 檢查

**修復建議：**
\`\`\`java
Optional.ofNullable(store.getOwner())
    .map(Owner::getName)
    .orElse("Unknown")
\`\`\`

需要我直接修改這個檔案嗎？` }
    ],
    test: [
        { type: 'prompt', text: '> 為 createStore 方法撰寫單元測試' },
        { type: 'thinking', text: '正在生成測試程式碼...' },
        { type: 'response', text: `🧪 已產生測試檔案 StoreServiceTest.java：

✅ testCreateStore_Success
✅ testCreateStore_DuplicateName
✅ testCreateStore_InvalidData
✅ testCreateStore_NullOwner

共 4 個測試案例，覆蓋率提升 15%
要執行測試嗎？` }
    ]
};

function handleTerminalInput(event) {
    if (event.key !== 'Enter') return;

    const input = document.getElementById('terminalInput');
    const body = document.getElementById('terminalBody');
    const text = input.value.trim();

    if (!text) return;

    // Add user input
    body.innerHTML += `<div class="terminal-line prompt">> ${text}</div>`;
    input.value = '';

    // Simple response
    setTimeout(() => {
        body.innerHTML += `<div class="terminal-line ai-response">🤖 我來幫你處理這個請求...</div>`;
        body.scrollTop = body.scrollHeight;
    }, 500);
}

function runDemoCommand(type) {
    const body = document.getElementById('terminalBody');
    const responses = demoResponses[type];

    if (!responses) return;

    let delay = 0;
    responses.forEach((item, index) => {
        setTimeout(() => {
            let className = 'terminal-line ';
            if (item.type === 'prompt') className += 'prompt';
            else if (item.type === 'thinking') className += 'output';
            else className += 'ai-response';

            const line = document.createElement('div');
            line.className = className;
            line.innerHTML = item.text.replace(/\n/g, '<br>');
            body.appendChild(line);
            body.scrollTop = body.scrollHeight;
        }, delay);

        delay += item.type === 'thinking' ? 800 : 1200;
    });
}

// Initialize when Reveal is ready
Reveal.on('ready', function() {
    // Initialize first quiz question
    if (document.getElementById('quizQuestion')) {
        document.getElementById('quizQuestion').textContent = quizQuestions[0].question;
    }
});
