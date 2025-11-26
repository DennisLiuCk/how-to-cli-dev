# Prompt Template: 線上問題排查

## 場景
- Production 告警
- 用戶回報問題
- Log 分析

---

## Template 1: 通用問題分析

```markdown
## 問題描述
[簡述問題現象]

## 環境資訊
- 服務: [service name]
- 環境: [prod/staging]
- 時間: [timestamp UTC]

## Error Log
```
[貼上完整 error log，包含 stack trace]
```

## 監控數據 (如有)
- 錯誤率: [before → after]
- 延遲: [p99 latency]
- 受影響: [數量/比例]

## 請分析
1. 這個問題的 root cause 是什麼？
2. 找出問題相關的程式碼
3. 提供解決方案（短期 + 長期）
```

---

## Template 2: Database 問題

```markdown
## 問題
資料庫相關錯誤/慢查詢

## Slow Query Log
```
[貼上慢查詢 log]
```

## Table Schema
```sql
[貼上相關的 CREATE TABLE]
```

## 目前的 Index
```sql
[貼上 SHOW INDEX 結果]
```

## 請分析
1. 這個查詢為什麼慢？
2. Rows_examined 和 Rows_sent 的比例說明什麼？
3. 應該加什麼 index？
4. 程式碼層面有什麼優化方式？
```

---

## Template 3: 記憶體問題

```markdown
## 問題
OOM / 記憶體洩漏

## Error Log
```
[貼上 OOM stack trace]
```

## JVM Metrics
- Heap: [used/max]
- GC: [頻率, 暫停時間]
- 觸發條件: [什麼請求導致]

## 請分析
1. 是哪段程式碼導致記憶體暴增？
2. 請分析 @[相關檔案:行號]
3. 如何避免一次載入過多資料？
```

---

## Template 4: 併發問題

```markdown
## 問題
Race condition / 資料不一致

## 問題描述
[例如：庫存超賣、重複扣款]

## Related Logs
```
[貼上多個 thread 的 log，標註時間戳]
```

## 請分析
1. 這是什麼類型的 concurrency 問題？
2. 請分析 @[相關程式碼]
3. 如何使用 [鎖/CAS/分布式鎖] 解決？
4. 提供解決方案的程式碼
```

---

## Template 5: 外部服務問題

```markdown
## 問題
呼叫外部服務失敗

## Error Log
```
[貼上 connection refused / timeout 等 log]
```

## 服務資訊
- 失敗的外部服務: [service name]
- 錯誤類型: [timeout/refused/5xx]
- 失敗率: [百分比]

## 請分析
1. 問題出在哪裡（本服務/外部服務/網路）？
2. 現有程式碼是否有 retry/circuit breaker？
3. 如何增加容錯能力？
```

---

## Template 6: 生成 Post-Mortem

```markdown
基於剛才的分析，請生成 Post-Mortem 報告：

格式：
## 事件摘要
| 項目 | 內容 |
|------|------|
| 時間 | |
| 持續時間 | |
| 嚴重程度 | |
| 影響範圍 | |

## 時間線
- HH:MM - 事件描述

## Root Cause

## 解決方案
### 立即處理
### 短期修復
### 長期改善

## Action Items
- [ ] 項目 (owner, deadline)
```

---

## 使用範例

### 範例: 完整的問題分析

```
我們的 order-api 在凌晨 2 點開始出現大量錯誤。

## 問題描述
用戶無法完成結帳，錯誤率從 0.1% 飆升到 15%

## 環境資訊
- 服務: order-api
- 環境: production
- 時間: 2024-01-15 02:00 - 02:45 UTC

## Error Log (from OpenSearch)
```
2024-01-15T02:15:30.123Z ERROR [order-api,trace-id=abc123]
c.e.order.service.PaymentService - Payment failed
java.net.SocketTimeoutException: Read timed out
    at java.net.SocketInputStream.read(SocketInputStream.java:200)
    at com.example.order.service.PaymentService.process(PaymentService.java:78)
    at com.example.order.service.OrderService.createOrder(OrderService.java:56)
```

## Grafana Metrics
- payment-api latency p99: 200ms → 15000ms
- order-api error rate: 0.1% → 15%
- payment-api success rate: 99.9% → 85%

## 請分析
1. 這個問題的 root cause
2. 讀取 @PaymentService.java:78 分析程式碼
3. 提供緊急處理方式
4. 長期如何增加系統韌性
```

---

## Tips

1. **提供完整 Log**
   - 包含 stack trace
   - 包含 trace ID
   - 標註時間戳

2. **提供量化數據**
   - 錯誤率
   - 影響用戶數
   - 持續時間

3. **說明已嘗試的步驟**
   - 減少重複分析
   - 避免重複建議

4. **要求可執行的方案**
   - 緊急處理步驟
   - 具體的程式碼修改
