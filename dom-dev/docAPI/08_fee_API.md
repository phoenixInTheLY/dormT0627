# 08 寮費管理 API 文档

> 对应详细设计：`08_fee_detailed_design.md`
> 对应前端 API：`src/api/fee.js`
> 对应页面：`src/views/fee/FeeList.vue`

---

## 1. 寮費一覧

**接口名称：** 寮費一覧（分页+筛选）

**功能描述：** 返回寮費记录的分页列表，支持按対象年月、社員、状态筛选。

**接口地址：** `/api/fees`

**请求方式：** GET

**权限要求：** ADMIN / FINANCE

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| page | int | 否 | 页码（默认1） | 1 |
| size | int | 否 | 每页件数（默认10） | 20 |
| targetYm | string | 否 | 対象年月（YYYYMM） | 202606 |
| employeeId | string | 否 | 社員ID | E001 |
| status | string | 否 | 状态：`DRAFT` / `CONFIRMED` | DRAFT |

### 响应参数

```json
{
  "code": 0,
  "data": {
    "total": 210,
    "items": [{
      "feeId": "F202606001",
      "employeeId": "E001",
      "employeeName": "山田太郎",
      "targetYearMonth": "202606",
      "dormitoryName": "東京第一寮",
      "roomName": "洋室",
      "areaSqm": 14.5,
      "stayDays": 30,
      "unitPrice": 200.00,
      "calculatedAmount": 87000.00,
      "status": "DRAFT",
      "statusLabel": "草稿",
      "confirmedAt": null,
      "createdAt": "2026-06-01T00:00:00"
    }]
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data.items[].feeId | string | 寮費ID |
| data.items[].employeeName | string | 社員名 |
| data.items[].targetYearMonth | string | 対象年月 |
| data.items[].areaSqm | number | 部屋面積（㎡） |
| data.items[].stayDays | int | 入居日数 |
| data.items[].unitPrice | number | 単価（円/㎡/日） |
| data.items[].calculatedAmount | number | 算出金額（円） |
| data.items[].status | string | DRAFT / CONFIRMED |
| data.items[].statusLabel | string | 状态显示名 |

---

## 2. 寮費詳細

**接口名称：** 寮費詳細

**功能描述：** 获取指定寮費记录的详细信息，包含计算根拠。

**接口地址：** `/api/fees/{id}`

**请求方式：** GET

**权限要求：** ADMIN / FINANCE

### 响应参数

```json
{
  "code": 0,
  "data": {
    "feeId": "F202606001",
    "employeeId": "E001",
    "employeeName": "山田太郎",
    "targetYearMonth": "202606",
    "dormitoryId": "D001",
    "dormitoryName": "東京第一寮",
    "roomId": "R001",
    "roomName": "洋室",
    "areaSqm": 14.5,
    "stayDays": 30,
    "unitPrice": 200.00,
    "calculatedAmount": 87000.00,
    "status": "CONFIRMED",
    "statusLabel": "確定",
    "confirmedAt": "2026-06-15T10:30:00",
    "createdAt": "2026-06-01T00:00:00"
  }
}
```

---

## 3. 寮費生成 ⭐

**接口名称：** 寮費生成

**功能描述：** 为指定対象年月自动生成寮費记录。计算式：`area_sqm × unit_price × stay_days`。

**接口地址：** `/api/fees/generate`

**请求方式：** POST

**权限要求：** ADMIN / FINANCE

### 功能说明

```mermaid
sequenceDiagram
    participant Client as 前端 (FeeListPage)
    participant Controller as FeeController
    participant Service as FeeService
    participant OccRepo as OccupancyHistoryRepo
    participant FeeRepo as FeeRepository

    Client->>Controller: POST /api/fees/generate {targetYearMonth:"202606"}
    Controller->>Service: generate(targetYm, employeeIds)

    Service->>FeeRepo: existsByTargetYm? (重複防止)
    alt 已存在
        Service-->>Controller: 409 该月已生成
    end

    Service->>OccRepo: 获取该月入住中的社員列表
    OccRepo-->>Service: occupancy records

    loop 每个入住社員
        Service->>Service: calculateStayDays(empId, targetYm)
        Service->>Service: getUnitPrice(empId)
        Service->>Service: calculatedAmount = area × price × days
        Service->>FeeRepo: INSERT fee (status=DRAFT)
    end

    Service-->>Controller: 生成结果
    Controller-->>Client: 200 OK
```

### 请求参数

```json
{
  "targetYearMonth": "202606",
  "employeeIds": ["E001", "E002"]
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| targetYearMonth | string | 是 | 対象年月（YYYYMM） | 202606 |
| employeeIds | array | 否 | 指定社員ID列表（空=全員） | ["E001"] |

### 响应参数

```json
{
  "code": 0,
  "message": "寮費を生成しました",
  "data": {
    "targetYearMonth": "202606",
    "totalGenerated": 35,
    "totalAmount": 3045000,
    "details": [{
      "feeId": "F202606001",
      "employeeId": "E001",
      "employeeName": "山田太郎",
      "areaSqm": 14.5,
      "stayDays": 30,
      "unitPrice": 200,
      "calculatedAmount": 87000
    }]
  }
}
```

---

## 4. 寮費確定

**接口名称：** 寮費確定

**功能描述：** 将指定寮費记录从「草稿」状态变更为「確定」。確定后不可编辑。

**接口地址：** `/api/fees/{id}/confirm`

**请求方式：** PUT

**权限要求：** FINANCE

### 响应参数

```json
{
  "code": 0,
  "message": "寮費を確定しました",
  "data": {
    "feeId": "F202606001",
    "status": "CONFIRMED",
    "confirmedAt": "2026-06-15T10:30:00"
  }
}
```

---

## 5. 確定取消

**接口名称：** 確定取消

**功能描述：** 将已確定的寮費记录恢复为「草稿」状态。

**接口地址：** `/api/fees/{id}/unconfirm`

**请求方式：** PUT

**权限要求：** FINANCE

### 响应参数

```json
{ "code": 0, "message": "確定を取り消しました" }
```

---

## 6. 社員寮費履歴

**接口名称：** 社員寮費履歴

**功能描述：** 获取指定社員的全部寮費记录。

**接口地址：** `/api/fees/employee/{employeeId}`

**请求方式：** GET

**权限要求：** ADMIN / FINANCE

---

## 7. 寮費エクスポート

**接口名称：** 寮費エクスポート

**功能描述：** 导出寮費数据为 CSV/Excel。

**接口地址：** `/api/fees/export`

**请求方式：** GET

**权限要求：** FINANCE

---

## 寮費計算式

```
calculated_amount = area_sqm × unit_price × stay_days

例: 14.5㎡ × 200円/㎡/日 × 30日 = 87,000 円
```

### 入居日数计算逻辑

- 取対象月（如2026-06-01 ~ 2026-06-30）与入居期间的交叉日数
- 月中入住：从入住日起算
- 月中退寮：到退寮日为止
- 跨月：分别计算每月日数

### 状态迁移

```
[DRAFT 草稿] ──confirm()──▶ [CONFIRMED 確定]
[CONFIRMED]  ──unconfirm()──▶ [DRAFT 草稿]
```
