# 04 社員管理 API 文档

> 对应详细设计：`04_employee_detailed_design.md`
> 对应前端 API：`src/api/employee.js`
> 对应页面：`src/views/employee/EmployeeList.vue`、`EmployeeDetail.vue`

---

## 1. 社員一覧

**接口名称：** 社員一覧（分页+筛选）

**功能描述：** 返回社員的分页列表，支持按区分、性别和关键词筛选。

**接口地址：** `/api/employees`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / HR

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| page | int | 否 | 页码（默认1） | 1 |
| size | int | 否 | 每页件数（默认10） | 20 |
| employeeType | string | 否 | 区分：`JP_REGULAR` / `JP_CONTRACT` / `CN_BUSINESS` | JP_REGULAR |
| gender | string | 否 | 性别：`MALE` / `FEMALE` | MALE |
| keyword | string | 否 | 社員ID/氏名模糊检索 | 山田 |

### 响应参数

#### 成功响应 (200)

```json
{
  "code": 0,
  "data": {
    "total": 120,
    "items": [{
      "employeeId": "E001",
      "employeeName": "山田太郎",
      "employeeType": "JP_REGULAR",
      "employeeTypeLabel": "日本正社員",
      "gender": "MALE",
      "genderLabel": "男性",
      "hasFirstUseDate": true,
      "firstUseDate": "2024-04-01",
      "currentStatus": "入居中",
      "createdAt": "2024-01-01T00:00:00"
    }]
  }
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| data.total | int | 是 | 总记录数 | 120 |
| data.items | array | 是 | 社員列表 | |
| data.items[].employeeId | string | 是 | 社員ID | E001 |
| data.items[].employeeName | string | 是 | 社員氏名 | 山田太郎 |
| data.items[].employeeType | string | 是 | 区分 | JP_REGULAR |
| data.items[].employeeTypeLabel | string | 是 | 区分显示名 | 日本正社員 |
| data.items[].gender | string | 是 | 性别 | MALE |
| data.items[].genderLabel | string | 是 | 性别显示名 | 男性 |
| data.items[].hasFirstUseDate | boolean | 是 | 是否有初回利用日 | true |
| data.items[].firstUseDate | string | 否 | 初回利用日 | 2024-04-01 |
| data.items[].currentStatus | string | 是 | 当前状态（入居中/退寮済/未入居） | 入居中 |
| data.items[].createdAt | string | 是 | 作成日時 | 2024-01-01T00:00:00 |

---

## 2. 社員詳細

**接口名称：** 社員詳細

**功能描述：** 获取指定社員的详细信息，包含当前入住状态。

**接口地址：** `/api/employees/{id}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / HR

### Path Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | string | 是 | 社員ID | E001 |

### 响应参数

```json
{
  "code": 0,
  "data": {
    "employeeId": "E001",
    "employeeName": "山田太郎",
    "employeeType": "JP_REGULAR",
    "employeeTypeLabel": "日本正社員",
    "gender": "MALE",
    "genderLabel": "男性",
    "firstUseDate": "2024-04-01",
    "currentStatus": "入居中",
    "currentOccupancy": {
      "occupancyId": "O202604001",
      "dormitoryName": "東京第一寮",
      "roomName": "洋室",
      "moveInDate": "2026-04-01"
    },
    "createdAt": "2024-01-01T00:00:00",
    "updatedAt": "2026-04-01T00:00:00"
  }
}
```

---

## 3. 社員新規登録

**接口名称：** 社員新規登録

**功能描述：** 注册新社員。社員ID不可重复。

**接口地址：** `/api/employees`

**请求方式：** POST

**权限要求：** ADMIN / HR

### 请求参数

```json
{
  "employeeId": "E120",
  "employeeName": "佐藤次郎",
  "employeeType": "JP_REGULAR",
  "gender": "MALE"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| employeeId | string | 是 | 社員ID（社員番号） | E120 |
| employeeName | string | 是 | 社員氏名（1-100文字） | 佐藤次郎 |
| employeeType | string | 是 | 区分：JP_REGULAR / JP_CONTRACT / CN_BUSINESS | JP_REGULAR |
| gender | string | 是 | 性别：MALE / FEMALE | MALE |

### 响应参数

#### 成功响应 (201)

```json
{ "code": 0, "message": "社員を作成しました", "data": { "employeeId": "E120" } }
```

### 社員区分说明

| 区分值 | 显示名 | 初回利用日対象 | 说明 |
|--------|--------|:---:|------|
| JP_REGULAR | 日本正社員 | ✅ | 正社員 |
| JP_CONTRACT | 日本契約社員 | ✅ | 契約社員 |
| CN_BUSINESS | 中国出張社員 | ❌ | 短期・中長期出張者 |

---

## 4. 社員編集

**接口名称：** 社員編集

**功能描述：** 更新社員信息。

**接口地址：** `/api/employees/{id}`

**请求方式：** PUT

**权限要求：** ADMIN / HR

### 请求参数

```json
{
  "employeeName": "山田太郎（異動）",
  "employeeType": "JP_REGULAR",
  "gender": "MALE"
}
```

### 响应参数

```json
{ "code": 0, "message": "社員を更新しました" }
```

---

## 5. 社員削除（逻辑删除）

**接口名称：** 社員削除

**功能描述：** 逻辑删除指定社員。

**接口地址：** `/api/employees/{id}`

**请求方式：** DELETE

**权限要求：** ADMIN

### 响应参数

```json
{ "code": 0, "message": "社員を削除しました" }
```

---

## 6. 社員高速検索（入居登録用）

**接口名称：** 社員高速検索

**功能描述：** 用于入居登记时的社員快速检索。输入 ≥2 字符触发搜索，返回匹配的社員列表。

**接口地址：** `/api/employees/search`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| q | string | 是 | 检索关键词（社員ID/氏名，2文字以上） | 山田 |
| limit | int | 否 | 返回件数上限（默认10） | 5 |

### 响应参数

```json
{
  "code": 0,
  "data": [{
    "employeeId": "E001",
    "employeeName": "山田太郎",
    "employeeType": "JP_REGULAR",
    "employeeTypeLabel": "日本正社員",
    "gender": "MALE",
    "genderLabel": "男性"
  }]
}
```

### 功能说明

```mermaid
sequenceDiagram
    participant Client as 前端 (MoveInDialog)
    participant Server as EmployeeController

    Client->>Server: GET /api/employees/search?q=山田&limit=10
    Server->>Server: LIKE检索 employee_id / employee_name
    Server-->>Client: 匹配社員列表
    Client->>Client: 选择后自动填充性别/区分
    Client->>Client: 触发BR-05性别一致性预检
```

---

## 7. 削除済み社員一覧

**接口名称：** 削除済み社員一覧

**功能描述：** 返回已逻辑删除的社員列表，支持分页。用于回收站功能，管理员可查看并恢复已删除的社員。

**接口地址：** `/api/employees/deleted`

**请求方式：** GET

**权限要求：** ADMIN

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| page | int | 否 | 页码（默认1） | 1 |
| size | int | 否 | 每页件数（默认10） | 20 |

### 响应参数

#### 成功响应 (200)

```json
{
  "code": 0,
  "data": {
    "total": 3,
    "items": [{
      "employeeId": "E005",
      "employeeName": "田中真由美",
      "employeeType": "JP_REGULAR",
      "employeeTypeLabel": "日本正社員",
      "gender": "FEMALE",
      "genderLabel": "女性",
      "hasFirstUseDate": true,
      "firstUseDate": "2025-04-01",
      "currentStatus": "削除済み",
      "createdAt": "2024-01-01T00:00:00"
    }]
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data.total | int | 削除済み社員総数 |
| data.items[].employeeId | string | 社員ID |
| data.items[].employeeName | string | 社員氏名 |
| data.items[].employeeType | string | 区分 |
| data.items[].employeeTypeLabel | string | 区分显示名 |
| data.items[].gender | string | 性別 |
| data.items[].genderLabel | string | 性別显示名 |
| data.items[].currentStatus | string | 固定为「削除済み」 |

### 错误码

| 错误码 | 说明 |
|-------|------|
| 401 | 未登录 |
| 403 | 权限不足（需要 ADMIN） |

---

## 8. 社員復元

**接口名称：** 社員復元

**功能描述：** 将已逻辑删除的社員恢复为有效状态（`is_deleted = 0`）。恢复后社員重新出现在正常列表中，社員ID保持不变。

**接口地址：** `/api/employees/{id}/restore`

**请求方式：** PUT

**权限要求：** ADMIN

### Path Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | string | 是 | 社員ID | E005 |

### 响应参数

#### 成功响应 (200)

```json
{ "code": 0, "message": "社員を復元しました" }
```

#### 错误响应 (404)

```json
{ "code": 404, "message": "社員が存在しません" }
```

### 错误码

| 错误码 | 说明 |
|-------|------|
| 401 | 未登录 |
| 403 | 权限不足（需要 ADMIN） |
| 404 | 指定社員ID不存在或未被删除 |

### 业务流程

```mermaid
sequenceDiagram
    participant User as 管理员
    participant UI as EmployeeList.vue
    participant API as EmployeeController
    participant DB as MySQL

    User->>UI: 切换「削除済み」模式
    UI->>API: GET /api/employees/deleted
    API->>DB: SELECT * WHERE is_deleted = 1
    DB-->>API: 削除済み社員列表
    API-->>UI: 显示已删除社員
    User->>UI: 点击「復元」按钮
    UI->>API: PUT /api/employees/E005/restore
    API->>DB: UPDATE SET is_deleted = 0
    DB-->>API: 更新成功
    API-->>UI: 復元成功
    UI->>UI: 刷新列表（E005 回到有效列表）
```
