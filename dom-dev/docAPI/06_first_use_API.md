# 06 初回利用日管理 API 文档

> 对应详细设计：`06_first_use_detailed_design.md`
> 对应前端 API：`src/api/firstUse.js`
> 对应页面：`src/views/firstUse/FirstUseList.vue`

---

## 1. 初回利用日一覧

**接口名称：** 初回利用日一覧（分页+筛选）

**功能描述：** 返回日本社員的初回利用日列表，支持警告对象筛选和关键词检索。

**接口地址：** `/api/first-use`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / HR

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| page | int | 否 | 页码（默认1） | 1 |
| size | int | 否 | 每页件数（默认10） | 20 |
| warningFlag | boolean | 否 | 仅显示警告对象（通算≥3年） | true |
| keyword | string | 否 | 社員ID/氏名检索 | 山田 |

### 响应参数

```json
{
  "code": 0,
  "data": {
    "total": 80,
    "items": [{
      "employeeId": "E001",
      "employeeName": "山田太郎",
      "employeeType": "JP_REGULAR",
      "employeeTypeLabel": "日本正社員",
      "firstUseDate": "2023-04-01",
      "totalUseDays": 1162,
      "warningFlag": true,
      "currentStatus": "入居中",
      "currentDormitory": "東京第一寮",
      "currentRoom": "洋室"
    }]
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data.items[].employeeId | string | 社員ID |
| data.items[].employeeName | string | 社員氏名 |
| data.items[].firstUseDate | string | 初回利用日 |
| data.items[].totalUseDays | int | 通算利用日数 |
| data.items[].warningFlag | boolean | 長期利用警告（≥1095日） |
| data.items[].currentStatus | string | 当前状态 |
| data.items[].currentDormitory | string | 当前寮 |
| data.items[].currentRoom | string | 当前部屋 |

---

## 2. 社員初回利用日詳細

**接口名称：** 社員初回利用日詳細

**接口地址：** `/api/first-use/{employeeId}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / HR

---

## 3. 長期利用者一覧

**接口名称：** 長期利用者一覧

**功能描述：** 返回通算利用日数超过阈值的社員列表。默认阈值 1095 日（约3年）。

**接口地址：** `/api/first-use/long-term`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / FINANCE

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| minDays | int | 否 | 最小利用日数（默认1095） | 730 |
| page | int | 否 | 页码 | 1 |
| size | int | 否 | 每页件数 | 20 |

### 响应参数

```json
{
  "code": 0,
  "data": {
    "total": 15,
    "items": [{
      "employeeId": "E001",
      "employeeName": "山田太郎",
      "firstUseDate": "2023-04-01",
      "totalUseDays": 1162,
      "currentDormitory": "東京第一寮",
      "currentRoom": "洋室",
      "currentStatus": "入居中"
    }]
  }
}
```

---

## 4. 長期利用者エクスポート

**接口名称：** 長期利用者エクスポート

**功能描述：** 将长期利用者列表导出为 Excel 文件。

**接口地址：** `/api/first-use/export`

**请求方式：** GET

**权限要求：** FINANCE

**响应类型：** `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` (Blob)

---

## 核心业务逻辑

### 通算利用日数计算

```
totalUseDays = DATEDIFF(lastDate, firstUseDate) + 1

其中：
  firstUseDate = MIN(move_in_date) WHERE employee_id = ?
  lastDate     = COALESCE(MAX(move_out_date), CURRENT_DATE)
```

### 长期利用警告判定 (BR-08)

```
warningFlag = totalUseDays >= 1095  (≈ 3年)
```

```mermaid
flowchart TD
    A[社員] --> B{日本社員?}
    B -->|No CN_BUSINESS| C[対象外]
    B -->|Yes| D{初回入居?}
    D -->|Yes| E[BR-06: first_use_date = move_in_date]
    D -->|No| F[BR-07: first_use_date 保持]
    E --> G[通算日数計算]
    F --> G
    G --> H{totalUseDays >= 1095?}
    H -->|Yes| I[BR-08: warningFlag = true ⚠️]
    H -->|No| J[正常]
```

### 业务规则

| 规则编号 | 说明 |
|----------|------|
| BR-06 | 初回利用日仅日本社員（JP_REGULAR/JP_CONTRACT）自动设定 |
| BR-07 | 初回利用日在部屋移动/退寮后也不覆盖 |
| BR-08 | 通算利用 ≥ 1095 日（3年）显示警告标志 |
