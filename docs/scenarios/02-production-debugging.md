# 情境二：線上問題排查

> 適用場景：Production issue debugging、從 OpenSearch/Glowroot/Grafana 分析 root cause

## 學習目標

完成本情境後，你將能夠：
- 有效地將線上問題資訊提供給 AI Agent
- 使用 AI 分析 error log 和 stack trace
- 找出問題的 root cause
- 生成問題分析報告

## 情境設定

```
凌晨 2 點，你收到 PagerDuty 告警：
order-api 的錯誤率突然升高，部分用戶無法完成結帳。

你需要快速找出問題並修復。
```

## 線上問題排查工作流

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         線上問題排查流程                                     │
└─────────────────────────────────────────────────────────────────────────────┘

    告警觸發                收集資訊               AI 分析              修復驗證
       │                      │                      │                    │
       ▼                      ▼                      ▼                    ▼
┌─────────────┐      ┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│ PagerDuty   │      │ OpenSearch  │      │ 分析 log   │      │ 部署修復   │
│ Grafana     │  ──▶ │ Glowroot    │  ──▶ │ 追蹤代碼   │  ──▶ │ 監控指標   │
│ 用戶回報    │      │ Trace ID    │      │ 找 root    │      │ 確認恢復   │
│             │      │             │      │ cause      │      │             │
└─────────────┘      └─────────────┘      └─────────────┘      └─────────────┘
```

## Step 1: 收集問題資訊

### 從監控系統收集

```
需要收集的資訊：

□ Grafana Dashboard
  ├─ 錯誤率變化曲線
  ├─ Response time 變化
  └─ 受影響的 endpoint

□ OpenSearch (ELK)
  ├─ Error level logs
  ├─ Stack trace
  └─ Trace ID

□ Glowroot
  ├─ Slow queries
  ├─ Transaction details
  └─ JVM metrics
```

### OpenSearch 查詢範例

```
// 查詢最近 1 小時的 ERROR log
level: ERROR AND service: order-api
| sort by @timestamp desc
| limit 100

// 查詢特定 endpoint 的錯誤
path: "/api/orders" AND status: 500
```

## Step 2: 提供 Log 給 AI 分析

### Prompt 結構模板

```markdown
## 問題描述
[簡述問題現象]

## 環境資訊
- 服務: [service name]
- 環境: [prod/staging/dev]
- 發生時間: [timestamp with timezone]

## 監控數據
- 錯誤率: [before → after]
- Response time: [p99 latency]
- 受影響用戶數: [count]

## Error Log (from OpenSearch)
```
[paste error log here]
```

## Trace ID (if available)
[trace-id]

## 已嘗試的排查
1. [步驟1]
2. [步驟2]

## 請幫我分析
1. 這個問題的 root cause 是什麼？
2. 在 codebase 中找出問題相關的程式碼
3. 提供解決方案
```

### 實際範例

```markdown
## 問題描述
用戶結帳時收到 "系統錯誤"，約 2% 的請求失敗

## 環境資訊
- 服務: order-api
- 環境: production
- 發生時間: 2024-01-15 02:30:00 UTC

## 監控數據
- 錯誤率: 0.1% → 2.3%
- Response time: p99 從 200ms 升到 2000ms
- 受影響用戶數: 約 500 人/小時

## Error Log (from OpenSearch)
```
2024-01-15T02:30:15.123Z ERROR [order-api,trace-id=7a8b9c0d]
c.e.order.service.PaymentService - Payment processing failed
org.springframework.web.client.ResourceAccessException:
I/O error on POST request for "http://payment-api:8080/api/process":
Connection refused
    at o.s.web.client.RestTemplate.doExecute(RestTemplate.java:785)
    at o.s.web.client.RestTemplate.execute(RestTemplate.java:711)
    at c.e.order.service.PaymentService.processPayment(PaymentService.java:67)
    at c.e.order.service.OrderService.createOrder(OrderService.java:123)
    at c.e.order.controller.OrderController.create(OrderController.java:45)
```

## 請幫我分析
1. 這個問題的 root cause 是什麼？
2. 找出 PaymentService.java:67 附近的程式碼
3. 為什麼是 2% 而不是全部失敗？
4. 提供短期和長期的解決方案
```

### 預期 AI 回應

```
根據 error log 分析：

## Root Cause 分析

這個錯誤是 **Connection refused**，表示 order-api 無法連接到 payment-api。

可能原因：
1. payment-api 服務部分實例 down 了
2. 網路連接問題
3. payment-api 超載，無法接受新連接

## 為什麼是 2% 失敗

從錯誤率來看，不是 payment-api 完全掛掉：
- 可能是 payment-api 的某個 Pod 不健康
- 或者 K8s 的健康檢查還沒將有問題的 Pod 移除
- 約 2% 的請求被 load balance 到故障節點

## 程式碼分析

讓我檢查 PaymentService.java:67...
[讀取檔案後的分析]

發現問題：沒有配置 connection timeout 和 retry 機制

## 解決方案

### 短期 (立即處理)
1. 檢查 payment-api 的 Pod 狀態
   kubectl get pods -l app=payment-api

2. 查看不健康 Pod 的 log
   kubectl logs <pod-name>

3. 如果是特定 Pod 問題，刪除讓其重建
   kubectl delete pod <pod-name>

### 長期 (程式碼改進)
1. 添加 RestTemplate timeout 設定
2. 加入 retry 機制 (使用 Spring Retry)
3. 加入 Circuit Breaker (使用 Resilience4j)
```

## Step 3: 追蹤程式碼

### 繼續深入分析的 Prompt

```
謝謝分析。請幫我：

1. 讀取 PaymentService.java 的完整內容
2. 找出 RestTemplate 是在哪裡配置的
3. 確認目前有沒有任何 timeout 設定
4. 列出需要修改的地方
```

## Step 4: 生成修復程式碼

### Prompt 範例

```
請幫我修改 PaymentService，加入以下改進：

1. 設定 connection timeout: 5 秒
2. 設定 read timeout: 10 秒
3. 使用 Spring Retry 加入重試機制：最多重試 3 次，間隔 1 秒
4. 加入適當的錯誤處理和 log

請按照專案現有的程式碼風格撰寫。
```

## 不同類型問題的分析模式

### 模式 A: Database 相關問題

```markdown
## 問題：慢查詢導致 timeout

## Error Log
```
2024-01-15 ERROR QueryTimeoutException:
Query execution was interrupted after 30000ms
Query: SELECT * FROM orders WHERE user_id = ? AND status = ?
```

## Slow Query Log (from MySQL/Glowroot)
```
Query_time: 35.234
Rows_examined: 1500000
Rows_sent: 50
```

## 請分析
1. 這個查詢為什麼慢？
2. 檢查相關的 table schema 和 index
3. 提供優化方案
```

### 模式 B: 記憶體相關問題

```markdown
## 問題：OOM (OutOfMemoryError)

## Error Log
```
java.lang.OutOfMemoryError: Java heap space
    at java.util.Arrays.copyOf(Arrays.java:3210)
    at java.util.ArrayList.grow(ArrayList.java:265)
    at c.e.order.service.ReportService.generateReport(ReportService.java:89)
```

## JVM Metrics (from Glowroot/Grafana)
- Heap used before crash: 1.8GB / 2GB
- GC frequency: increased 10x in last hour
- Trigger: Large export request

## 請分析
1. 哪段程式碼導致記憶體暴增？
2. 分析 ReportService.java:89 附近的程式碼
3. 提供修復方案
```

### 模式 C: Concurrency 相關問題

```markdown
## 問題：庫存超賣

## 問題描述
商品庫存 100，但賣出了 105 件

## Related Logs
```
Thread-1: 10:00:00.100 checking stock: 100
Thread-2: 10:00:00.101 checking stock: 100
Thread-1: 10:00:00.150 deducting: 100 - 5 = 95
Thread-2: 10:00:00.151 deducting: 100 - 10 = 90  // Wrong!
```

## 請分析
1. 這是什麼類型的 concurrency 問題？
2. 檢查庫存扣減的程式碼
3. 提供使用 Redis 分布式鎖的解決方案
```

## 分析報告模板

### Prompt 產生分析報告

```
基於剛才的分析，請幫我生成一份問題分析報告 (Post-Mortem)：

格式要求：
1. 問題摘要
2. 時間線
3. 影響範圍
4. Root Cause
5. 解決方案
6. 預防措施
7. Action Items

用於向 PM 和主管報告。
```

### AI 生成的報告範例

```markdown
# Production Issue Report - Order API Payment Failure

## 問題摘要
| 項目 | 內容 |
|------|------|
| 發生時間 | 2024-01-15 02:30 - 03:45 UTC |
| 持續時間 | 75 分鐘 |
| 嚴重程度 | P2 - Major |
| 受影響用戶 | ~625 人 (2% 錯誤率 × 流量) |

## 時間線
- 02:30 - 開始出現錯誤
- 02:35 - 觸發 PagerDuty 告警
- 02:40 - 值班工程師開始調查
- 03:00 - 確認 root cause
- 03:15 - 部署修復
- 03:45 - 確認恢復正常

## Root Cause
payment-api 的 Pod memory-leak-001 因記憶體洩漏變得不穩定，
但 K8s health check 未能及時偵測，導致部分流量仍被導向該節點。

## 解決方案
1. 立即：刪除問題 Pod
2. 短期：修復 memory leak
3. 長期：加入 circuit breaker 和 retry 機制

## Action Items
- [ ] 修復 payment-api memory leak (owner: @engineer-a)
- [ ] 加強 health check 靈敏度 (owner: @sre-team)
- [ ] order-api 加入 retry 機制 (owner: @engineer-b)
```

## 重點回顧

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                      線上問題排查的 AI 輔助流程                              │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│   📋 收集資訊                                                               │
│      • 從 OpenSearch 取得 Error log + Stack trace                          │
│      • 從 Grafana 取得監控指標                                              │
│      • 記錄 Trace ID 以便追蹤                                               │
│                                                                              │
│   📝 結構化提問                                                             │
│      • 使用模板確保資訊完整                                                 │
│      • 附上原始 log，不要只描述                                             │
│      • 說明環境與時間資訊                                                   │
│                                                                              │
│   🔍 追蹤程式碼                                                             │
│      • 讓 AI 根據 stack trace 定位程式碼                                   │
│      • 分析上下游呼叫                                                       │
│      • 找出根本原因                                                         │
│                                                                              │
│   📄 產出報告                                                               │
│      • 讓 AI 生成 Post-Mortem 報告                                         │
│      • 明確列出 Action Items                                                │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 下一步

→ [03-documentation-writing.md](./03-documentation-writing.md)
