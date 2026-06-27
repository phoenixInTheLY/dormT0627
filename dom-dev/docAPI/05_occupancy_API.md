# 05 入退寮管理 API 文档

> 对应详细设计：`05_occupancy_detailed_design.md`
> 对应前端 API：`src/api/occupancy.js`
> 对应页面：`src/views/occupancy/OccupancyList.vue`

---

## 1. 入退寮履歴一覧

**接口名称：** 入退寮履歴一覧（分页+筛选）

**功能描述：** 返回入退寮历史记录的分页列表，支持关键词和状态筛选。

**接口地址：** `/api/occupancy`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| page | int | 否 | 页码（默认1） | 1 |
| size | int | 否 | 每页件数（默认10） | 20 |
| keyword | string | 否 | 社員名/寮/部屋检索 | 山田 |
| status | string | 否 | 状态：`ACTIVE`（入居中）/ `COMPLETED`（退寮済） | ACTIVE |

### 响应参数

```json
{
  "code": 0,
  "data": {
    "total": 250,
    "items": [{
      "occupancyId": "O202604001",
      "employeeId": "E001",
      "employeeName": "山田太郎",
      "dormitoryId": "D001",
      "dormitoryName": "東京第一寮",
      "roomId": "R001",
      "roomName": "洋室",
      "moveInDate": "2026-04-01",
      "moveOutDate": null,
      "moveOutReason": null,
      "firstUseDate": "2026-04-01",
      "isFirstUse": true,
      "createdAt": "2026-04-01T09:00:00"
    }]
  }
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| data.items[].occupancyId | string | 是 | 入居履歴ID | O202604001 |
| data.items[].employeeName | string | 是 | 社員名 | 山田太郎 |
| data.items[].dormitoryName | string | 是 | 寮名称 | 東京第一寮 |
| data.items[].roomName | string | 是 | 部屋名称 | 洋室 |
| data.items[].moveInDate | string | 是 | 入寮日 | 2026-04-01 |
| data.items[].moveOutDate | string | 否 | 退寮日（null=入居中） | null |
| data.items[].firstUseDate | string | 否 | 初回利用日 | 2026-04-01 |
| data.items[].isFirstUse | boolean | 是 | 是否为初回入居 | true |

---

## 2. 入居記録詳細

**接口名称：** 入居記録詳細

**接口地址：** `/api/occupancy/{id}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

---

## 3. 入居登録 ⭐

**接口名称：** 入居登録

**功能描述：** 核心业务流程。执行多重业务规则检查（BR-03/04/05/06）后创建入住记录。

**接口地址：** `/api/occupancy/move-in`

**请求方式：** POST

**权限要求：** ADMIN / MANAGER

### 功能说明

```mermaid
sequenceDiagram
    participant Client as 前端 (MoveInDialog)
    participant Controller as OccupancyController
    participant Service as OccupancyService
    participant EmpSvc as EmployeeService
    participant DormSvc as DormitoryService
    participant RoomSvc as RoomService
    participant DB as MySQL

    Client->>Controller: POST /api/occupancy/move-in
    Controller->>Service: moveIn(dto)

    Service->>EmpSvc: getById(employeeId)
    EmpSvc-->>Service: employee{gender, employeeType}
    Service->>DormSvc: getById(dormitoryId)
    DormSvc-->>Service: dorm{dormitoryType}
    Service->>RoomSvc: getById(roomId)
    RoomSvc-->>Service: room

    rect rgb(255, 240, 240)
        Note over Service: BR-05 性別一致チェック
        alt employee.gender ≠ dorm.dormitoryType
            Service-->>Controller: 409 GenderMismatch
            Controller-->>Client: 性別不一致エラー
        end
    end

    rect rgb(255, 250, 240)
        Note over Service: BR-03 部屋期間重複チェック
        Service->>DB: findByRoomAndPeriod(roomId, start, end)
        alt 重複あり
            Service-->>Controller: 409 RoomConflict
            Controller-->>Client: 部屋重複エラー
        end
    end

    rect rgb(240, 250, 255)
        Note over Service: BR-04 社員期間重複チェック
        Service->>DB: findByEmployeeAndPeriod(empId, start, end)
        alt 重複あり
            Service-->>Controller: 409 EmployeeConflict
            Controller-->>Client: 社員重複エラー
        end
    end

    Service->>Service: buildEntity

    rect rgb(240, 255, 240)
        Note over Service: BR-06 初回利用日設定
        alt 日本社員 AND 初回入居
            Service->>DB: SET first_use_date = moveInDate
        end
    end

    Service->>DB: INSERT occupancy_history
    Service-->>Controller: occupancyId
    Controller-->>Client: 201 Created
```

### 请求参数

```json
{
  "employeeId": "E001",
  "dormitoryId": "D001",
  "roomId": "R001",
  "moveInDate": "2026-06-01",
  "expectedMoveOutDate": null
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| employeeId | string | 是 | 社員ID | E001 |
| dormitoryId | string | 是 | 寮ID | D001 |
| roomId | string | 是 | 部屋ID | R001 |
| moveInDate | string | 是 | 入寮日（YYYY-MM-DD） | 2026-06-01 |
| expectedMoveOutDate | string | 否 | 预计退寮日（YYYY-MM-DD） | 2027-06-01 |

### 响应参数

#### 成功响应 (201)

```json
{
  "code": 0,
  "message": "入居を登録しました",
  "data": {
    "occupancyId": "O202606001",
    "employeeId": "E001",
    "employeeName": "山田太郎",
    "dormitoryName": "東京第一寮",
    "roomName": "洋室",
    "moveInDate": "2026-06-01",
    "firstUseDate": "2026-06-01",
    "isFirstUse": true
  }
}
```

#### 错误响应 (409) — BR-05 性别不一致

```json
{
  "code": 409,
  "ruleCode": "BR-05",
  "message": "入居者の性別が寮種別と一致しません。この寮は男性寮です",
  "data": { "employeeGender": "FEMALE", "dormitoryType": "MALE" }
}
```

#### 错误响应 (409) — BR-03 部屋重复

```json
{
  "code": 409,
  "ruleCode": "BR-03",
  "message": "この部屋は指定期間内に既に入居者がいます",
  "data": {
    "conflictingOccupancy": {
      "occupancyId": "O202604001",
      "employeeName": "鈴木一郎",
      "moveInDate": "2026-04-01",
      "moveOutDate": null
    }
  }
}
```

#### 错误响应 (409) — BR-04 社員重复

```json
{
  "code": 409,
  "ruleCode": "BR-04",
  "message": "この社員は指定期間内に他の寮に入居しています",
  "data": {
    "conflictingOccupancy": {
      "occupancyId": "O202603001",
      "dormitoryName": "大阪第一寮",
      "roomName": "和室"
    }
  }
}
```

---

## 4. 退寮登録

**接口名称：** 退寮登録

**功能描述：** 为指定入住记录登记退寮。退寮日必须 ≥ 入寮日。

**接口地址：** `/api/occupancy/{id}/move-out`

**请求方式：** POST

**权限要求：** ADMIN / MANAGER

### 请求参数

```json
{
  "moveOutDate": "2026-06-30",
  "moveOutReason": "転勤のため"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| moveOutDate | string | 是 | 退寮日（YYYY-MM-DD，≥入寮日） | 2026-06-30 |
| moveOutReason | string | 否 | 退寮理由（0-255文字） | 転勤のため |

### 响应参数

```json
{
  "code": 0,
  "message": "退寮を登録しました",
  "data": {
    "occupancyId": "O202604001",
    "moveOutDate": "2026-06-30",
    "moveOutReason": "転勤のため"
  }
}
```

---

## 5. 期間重複事前チェック

**接口名称：** 期間重複事前チェック

**功能描述：** 在前端提交入居登记前进行预检查，提前发现冲突。

**接口地址：** `/api/occupancy/check-conflict`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| employeeId | string | 是 | 社員ID |
| roomId | string | 是 | 部屋ID |
| moveInDate | string | 是 | 入寮日 |

### 响应参数

```json
{
  "code": 0,
  "data": {
    "hasConflict": false,
    "conflicts": []
  }
}
```

---

## 业务规则汇总

| 规则编号 | 触发时机 | 说明 |
|----------|----------|------|
| BR-03 | 入居登録 | 同一部屋同一期間で複数人入居禁止 |
| BR-04 | 入居登録 | 同一社員の入居期間重複禁止 |
| BR-05 | 入居登録 | 入居者の性別と寮種別が一致すること |
| BR-06 | 入居登録 | 日本社員の初回入居時に first_use_date 自動設定 |
| BR-07 | 全操作 | first_use_date は上書き禁止 |
