# Production Issue Sample Logs

> 用於演示如何使用 AI Agent 分析線上問題

## 範例 1: Database Connection Issue

### OpenSearch Log Query
```
service: order-api AND level: ERROR AND message: *connection*
```

### Error Log
```
2024-01-15T10:23:45.123Z ERROR [order-api,trace-id=abc123def456]
c.e.order.service.impl.OrderServiceImpl - Failed to create order for user: 12345
org.springframework.dao.DataAccessResourceFailureException: Unable to acquire JDBC Connection
    at org.springframework.jdbc.datasource.DataSourceUtils.getConnection(DataSourceUtils.java:82)
    at org.hibernate.engine.jdbc.connections.internal.DatasourceConnectionProviderImpl.getConnection(DatasourceConnectionProviderImpl.java:122)
    at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.initiateService(JdbcEnvironmentInitiator.java:181)
    at com.example.order.repository.OrderRepository.save(OrderRepository.java:45)
    at com.example.order.service.impl.OrderServiceImpl.createOrder(OrderServiceImpl.java:67)
    at com.example.order.controller.OrderController.createOrder(OrderController.java:32)
Caused by: com.mysql.cj.jdbc.exceptions.CommunicationsException: Communications link failure
    at com.mysql.cj.jdbc.exceptions.SQLError.createCommunicationsException(SQLError.java:174)
    at com.mysql.cj.jdbc.exceptions.SQLExceptionsMapping.translateException(SQLExceptionsMapping.java:64)
    ... 15 more
```

### Grafana Metrics
```
Time: 10:23:00 - 10:25:00
- order_api_error_rate: 0.1% → 45%
- mysql_connection_pool_active: 50 → 50 (max)
- mysql_connection_pool_pending: 0 → 200
- response_time_p99: 200ms → 30000ms
```

### 分析 Prompt 範例
```
請分析以下線上問題：

Error Log:
[貼上上方 log]

Metrics 變化:
[貼上 Grafana 數據]

問題：
1. 這個錯誤的 root cause 是什麼？
2. 為什麼錯誤率從 0.1% 飆升到 45%？
3. 應該如何緊急處理？
4. 長期應該如何避免？
```

---

## 範例 2: Memory Leak / OOM

### Error Log
```
2024-01-15T14:30:22.456Z ERROR [order-api,trace-id=xyz789]
c.e.order.service.ReportService - Failed to generate sales report
java.lang.OutOfMemoryError: Java heap space
    at java.base/java.util.Arrays.copyOf(Arrays.java:3720)
    at java.base/java.util.ArrayList.grow(ArrayList.java:265)
    at java.base/java.util.ArrayList.add(ArrayList.java:486)
    at com.example.order.service.ReportService.loadAllOrders(ReportService.java:89)
    at com.example.order.service.ReportService.generateSalesReport(ReportService.java:45)
    at com.example.order.controller.ReportController.getSalesReport(ReportController.java:28)
```

### JVM Metrics (from Glowroot)
```
Before OOM:
- Heap Used: 1.9GB / 2GB (95%)
- GC Frequency: Every 2 seconds
- GC Pause Time: Average 500ms

Trigger:
- Request: GET /api/v1/reports/sales?from=2023-01-01&to=2024-01-15
- Estimated rows: 500,000 orders
```

### 分析 Prompt 範例
```
我們的 order-api 發生 OOM 錯誤。

Stack Trace:
[貼上上方 log]

JVM 狀態:
[貼上 metrics]

觸發請求:
[貼上請求資訊]

請分析：
1. 這個 OOM 的根本原因
2. 請閱讀 @ReportService.java:89 分析問題程式碼
3. 如何修改程式碼避免載入過多資料到記憶體
```

---

## 範例 3: Concurrency Issue (Race Condition)

### Business Report
```
From: PM
Subject: 庫存超賣問題

我們收到用戶回報：
- 商品 SKU-12345 的庫存設定為 100
- 但實際售出了 105 件
- 有 5 位用戶下單成功後被告知缺貨

請調查原因。
```

### Related Logs
```
2024-01-15T16:00:00.100Z INFO [order-api,trace-id=t001]
InventoryService - Checking stock for SKU-12345, current: 100, requested: 5

2024-01-15T16:00:00.101Z INFO [order-api,trace-id=t002]
InventoryService - Checking stock for SKU-12345, current: 100, requested: 8

2024-01-15T16:00:00.150Z INFO [order-api,trace-id=t001]
InventoryService - Stock deducted for SKU-12345: 100 - 5 = 95

2024-01-15T16:00:00.151Z INFO [order-api,trace-id=t002]
InventoryService - Stock deducted for SKU-12345: 100 - 8 = 92  // BUG!
```

### 分析 Prompt 範例
```
我們發現庫存超賣問題。

情況描述：
- 商品庫存 100，但賣出 105 件
- PM 報告有 5 位用戶下單成功但被告知缺貨

Log 分析:
[貼上上方 log]

請分析：
1. 這是什麼類型的 concurrency 問題？
2. 閱讀 @InventoryService.java 分析問題程式碼
3. 如何使用分布式鎖解決這個問題？
4. 提供使用 Redis 實作的解決方案
```

---

## 範例 4: Slow Query

### Slow Query Log
```
# Time: 2024-01-15T18:45:00.000000Z
# User@Host: order_app[order_app] @ 10.0.1.50 [10.0.1.50]
# Query_time: 45.234  Lock_time: 0.001 Rows_sent: 50  Rows_examined: 2500000
SET timestamp=1705344300;
SELECT o.*, oi.*
FROM orders o
LEFT JOIN order_items oi ON o.id = oi.order_id
WHERE o.user_id = 12345
ORDER BY o.created_at DESC;
```

### Table Info
```sql
-- orders table
CREATE TABLE orders (
    id BIGINT PRIMARY KEY,
    user_id BIGINT,
    status VARCHAR(20),
    created_at DATETIME,
    -- ... other columns
    INDEX idx_status (status)
    -- 注意：沒有 user_id 的 index
);

-- 總行數：250 萬
```

### 分析 Prompt 範例
```
我們發現一個慢查詢：

Slow Query Log:
[貼上 log]

Table Schema:
[貼上 schema]

問題：
1. 這個查詢為什麼慢？
2. Rows_examined: 2500000 表示什麼？
3. 應該加什麼 index？
4. 還有其他優化方式嗎？
```

---

## 使用說明

1. 在簡報中展示這些 log 範例
2. 演示如何將 log 貼給 AI Agent 分析
3. 展示 AI 如何定位問題程式碼
4. 展示 AI 如何提供解決方案

## Tips

- 提供完整的 stack trace，不要只擷取部分
- 附上時間點和 trace ID
- 說明問題的影響範圍（錯誤率、受影響用戶數）
- 提供相關的 metrics 變化
