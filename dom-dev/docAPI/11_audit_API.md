# 11 操作ログ API 文档

> 对应详细设计：`11_audit_detailed_design.md`
> 对应前端 API：`src/api/audit.js`
> 对应页面：`src/views/audit/AuditLog.vue`

---

## 1. 操作ログ一覧

**接口名称：** 操作ログ一覧（分页+筛选）

**功能描述：** 返回操作日志的分页列表，支持按操作种别、日期区间、操作者、关键词筛选。日志量较大，默认每页 20 条。

**接口地址：** `/api/audit-logs`

**请求方式：** GET

**权限要求：** ADMIN

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| page | int | 否 | 页码（默认1） | 1 |
| size | int | 否 | 每页件数（默认20） | 50 |
| operationType | string | 否 | 操作种别：`OCCUPANCY` / `FEE` / `EQUIPMENT` | OCCUPANCY |
| startDate | string | 否 | 开始日（YYYY-MM-DD） | 2026-06-01 |
| endDate | string | 否 | 终了日（YYYY-MM-DD） | 2026-06-30 |
| operator | string | 否 | 操作者检索 | admin |
| keyword | string | 否 | 対象ID/説明检索 | 山田 |

### 响应参数

```json
{
  "code": 0,
  "data": {
    "total": 250,
    "items": [{
      "logId": 12345,
      "operationType": "OCCUPANCY",
      "operationTypeLabel": "入退寮",
      "action": "MOVE_IN",
      "targetId": "O202606001",
      "targetDesc": "山田太郎 入居 - 東京第一寮 洋室",
      "operator": "admin",
      "beforeData": null,
      "afterData": {
        "employeeId": "E001",
        "roomId": "R001",
        "moveInDate": "2026-06-01"
      },
      "createdAt": "2026-06-01T09:15:00"
    }, {
      "logId": 12346,
      "operationType": "FEE",
      "operationTypeLabel": "寮費決定",
      "action": "CONFIRM",
      "targetId": "F202605001",
      "targetDesc": "山田太郎 2026年5月 寮費確定",
      "operator": "finance_sato",
      "beforeData": { "status": "DRAFT" },
      "afterData": { "status": "CONFIRMED" },
      "createdAt": "2026-06-01T10:30:00"
    }]
  }
}
```

| 参数名 | 类型 | 说明 | 示例值 |
|-------|------|------|--------|
| data.total | int | 总记录数 | 250 |
| data.items[].logId | int | 日志ID（自动採番） | 12345 |
| data.items[].operationType | string | 操作种别 | OCCUPANCY |
| data.items[].operationTypeLabel | string | 操作种别显示名 | 入退寮 |
| data.items[].action | string | 操作动作 | MOVE_IN |
| data.items[].targetId | string | 対象ID | O202606001 |
| data.items[].targetDesc | string | 対象説明 | 山田太郎 入居 - ... |
| data.items[].operator | string | 操作者 | admin |
| data.items[].beforeData | object | 変更前数据（null=新建） | null |
| data.items[].afterData | object | 変更後数据 | {...} |
| data.items[].createdAt | string | 操作日時 | 2026-06-01T09:15:00 |

### 操作种别色标

| 种别 | 色标 | 说明 |
|------|:--:|------|
| OCCUPANCY | 🔵 蓝 | 入退寮操作 |
| FEE | 🟢 绿 | 寮費決定操作 |
| EQUIPMENT | 🟠 橙 | 備品処理操作 |

---

## 2. 操作ログ詳細

**接口名称：** 操作ログ詳細

**功能描述：** 获取指定日志的完整详情，包含 before/after JSON Diff 和 IP 地址等审计信息。

**接口地址：** `/api/audit-logs/{id}`

**请求方式：** GET

**权限要求：** ADMIN

### 响应参数

```json
{
  "code": 0,
  "data": {
    "logId": 12345,
    "operationType": "OCCUPANCY",
    "operationTypeLabel": "入退寮",
    "action": "MOVE_IN",
    "targetId": "O202606001",
    "targetDesc": "山田太郎 入居 - 東京第一寮 洋室",
    "operator": "admin",
    "ipAddress": "192.168.1.100",
    "requestId": "req-abc123",
    "beforeData": null,
    "afterData": {
      "employeeId": "E001",
      "employeeName": "山田太郎",
      "dormitoryId": "D001",
      "dormitoryName": "東京第一寮",
      "roomId": "R001",
      "roomName": "洋室",
      "moveInDate": "2026-06-01"
    },
    "createdAt": "2026-06-01T09:15:00"
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data.ipAddress | string | 操作元 IP 地址 |
| data.requestId | string | 请求追踪 ID |

---

## 3. 操作ログエクスポート

**接口名称：** 操作ログエクスポート

**功能描述：** 将当前筛选条件下的操作日志导出为 CSV。

**接口地址：** `/api/audit-logs/export`

**请求方式：** GET

**权限要求：** ADMIN

**响应类型：** `text/csv` (Blob)

### Query Parameters（与一覧相同）

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| operationType | string | 否 | 操作种别 |
| startDate | string | 否 | 开始日 |
| endDate | string | 否 | 终了日 |
| operator | string | 否 | 操作者 |

---

## AOP 自动记录机制

```mermaid
sequenceDiagram
    participant Caller as 业务调用方
    participant Aspect as AuditLogAspect
    participant Service as 业务Service
    participant AuditSvc as AuditLogService
    participant DB as MySQL

    Caller->>Aspect: moveIn(dto) [@Auditable]
    
    Aspect->>Aspect: 获取 operator = SecurityContext.currentUser
    Aspect->>Aspect: 提取 targetId
    
    opt logBefore = true
        Aspect->>DB: SELECT before_data
    end
    
    Aspect->>Service: proceed() 执行原方法
    
    alt 成功
        Service-->>Aspect: result
        Aspect->>DB: SELECT after_data
        Aspect->>AuditSvc: record(type, targetId, action, operator, before, after)
        AuditSvc->>DB: INSERT audit_log
        Aspect-->>Caller: result
    else 异常
        Service-->>Aspect: throw Exception
        Aspect->>AuditSvc: recordFailure(type, targetId, operator, error)
        Aspect-->>Caller: throw Exception
    end
```

### @Auditable 注解说明

```java
@Auditable(
    operationType = OperationType.OCCUPANCY,  // OCCUPANCY / FEE / EQUIPMENT
    action = "MOVE_IN",                       // MOVE_IN / MOVE_OUT / CONFIRM / ...
    entityClass = OccupancyHistory.class,     // 实体类
    logBefore = true                          // 是否记录变更前数据
)
```

### 记录対象操作

| 操作种别 | Action | 触发方法 |
|----------|--------|----------|
| OCCUPANCY | MOVE_IN | OccupancyService.moveIn() |
| OCCUPANCY | MOVE_OUT | OccupancyService.moveOut() |
| FEE | CONFIRM | FeeService.confirm() |
| FEE | UNCONFIRM | FeeService.unconfirm() |
| EQUIPMENT | CREATE | EquipmentProcessService.create() |
| EQUIPMENT | UPDATE | EquipmentProcessService.update() |

---

## 数据保持策略

| 策略 | 说明 |
|------|------|
| 在线保持 | 2 年（`created_at >= DATE_SUB(NOW(), INTERVAL 2 YEAR)`） |
| 归档 | 2 年以上数据自动迁移至 `audit_log_archive` 表 |
| 归档 Job | 每月 1 日凌晨执行 |
| 总保留 | 至少 5 年 |
