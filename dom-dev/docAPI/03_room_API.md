# 03 部屋管理 API 文档

> 对应详细设计：`03_room_detailed_design.md`
> 对应前端 API：`src/api/room.js`
> 对应页面：`src/views/room/RoomDetail.vue`

---

## 1. 指定寮の部屋一覧

**接口名称：** 指定寮の部屋一覧

**功能描述：** 获取指定寮下的全部部屋列表，包含实时入住状态和当前入住者信息。

**接口地址：** `/api/dormitories/{dormitoryId}/rooms`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### Path Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| dormitoryId | string | 是 | 寮ID | D001 |

### 响应参数

#### 成功响应 (200)

```json
{
  "code": 0,
  "data": {
    "dormitoryId": "D001",
    "dormitoryName": "東京第一寮",
    "dormitoryType": "MALE",
    "rooms": [{
      "roomId": "R001",
      "roomName": "洋室",
      "areaSqm": 14.5,
      "capacity": 1,
      "status": "OCCUPIED",
      "statusLabel": "入居中",
      "currentOccupant": {
        "employeeId": "E001",
        "employeeName": "山田太郎",
        "moveInDate": "2026-04-01"
      }
    }, {
      "roomId": "R002",
      "roomName": "手前洋室",
      "areaSqm": 12.0,
      "capacity": 1,
      "status": "VACANT",
      "statusLabel": "空室"
    }]
  }
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| data.dormitoryId | string | 是 | 寮ID | D001 |
| data.dormitoryName | string | 是 | 寮名称 | 東京第一寮 |
| data.dormitoryType | string | 是 | 寮种别 | MALE |
| data.rooms | array | 是 | 部屋列表 | |
| data.rooms[].roomId | string | 是 | 部屋ID | R001 |
| data.rooms[].roomName | string | 是 | 部屋名称 | 洋室 |
| data.rooms[].areaSqm | number | 是 | 面积（㎡） | 14.5 |
| data.rooms[].capacity | int | 是 | 定员 | 1 |
| data.rooms[].status | string | 是 | 状态：VACANT/OCCUPIED/RESERVED | OCCUPIED |
| data.rooms[].statusLabel | string | 是 | 状态显示名 | 入居中 |
| data.rooms[].currentOccupant | object | 否 | 当前入住者（空室时为null） | |

---

## 2. 部屋詳細

**接口名称：** 部屋詳細

**功能描述：** 获取指定部屋的详细信息，包含当前入住者和入住履历。

**接口地址：** `/api/rooms/{roomId}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### Path Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| roomId | string | 是 | 部屋ID | R001 |

### 响应参数

#### 成功响应 (200)

```json
{
  "code": 0,
  "data": {
    "roomId": "R001",
    "roomName": "洋室",
    "areaSqm": 14.5,
    "capacity": 1,
    "dormitoryId": "D001",
    "dormitoryName": "東京第一寮",
    "dormitoryType": "MALE",
    "status": "OCCUPIED",
    "statusLabel": "入居中",
    "currentOccupant": {
      "employeeId": "E001",
      "employeeName": "山田太郎",
      "moveInDate": "2026-04-01",
      "expectedMoveOutDate": null
    },
    "createdAt": "2026-01-01T00:00:00",
    "updatedAt": "2026-01-01T00:00:00"
  }
}
```

---

## 3. 部屋新規登録

**接口名称：** 部屋新規登録

**功能描述：** 在指定寮下创建新部屋。同一寮内名称不可重复。

**接口地址：** `/api/rooms`

**请求方式：** POST

**权限要求：** ADMIN / MANAGER

### 请求参数

```json
{
  "dormitoryId": "D001",
  "roomName": "奥洋室",
  "areaSqm": 10.0,
  "capacity": 1
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| dormitoryId | string | 是 | 寮ID（必须存在于dormitory表） | D001 |
| roomName | string | 是 | 部屋名称（1-50文字，同一寮内唯一） | 奥洋室 |
| areaSqm | number | 是 | 面积（>0，小数点1位） | 10.0 |
| capacity | int | 是 | 定员（默认1，最大4） | 1 |

### 响应参数

#### 成功响应 (201)

```json
{ "code": 0, "message": "部屋を作成しました", "data": { "roomId": "R006" } }
```

#### 错误响应 (409) — 名称重复

```json
{ "code": 409, "message": "この寮内に同名の部屋が既に存在します" }
```

---

## 4. 部屋編集

**接口名称：** 部屋編集

**功能描述：** 更新部屋信息（名称、面积、定员）。

**接口地址：** `/api/rooms/{roomId}`

**请求方式：** PUT

**权限要求：** ADMIN / MANAGER

### 请求参数

```json
{
  "roomName": "洋室（リフォーム済）",
  "areaSqm": 15.0,
  "capacity": 1
}
```

### 响应参数

```json
{ "code": 0, "message": "部屋を更新しました" }
```

---

## 5. 部屋削除（逻辑删除）

**接口名称：** 部屋削除

**功能描述：** 逻辑删除指定部屋。如果有关联入住记录则拒绝。

**接口地址：** `/api/rooms/{roomId}`

**请求方式：** DELETE

**权限要求：** ADMIN

### 响应参数

#### 成功响应 (200)

```json
{ "code": 0, "message": "部屋を削除しました" }
```

#### 错误响应 (409)

```json
{
  "code": 409,
  "message": "この部屋に入居履歴があるため削除できません",
  "data": { "historyCount": 5 }
}
```

---

## 6. 部屋入居履歴

**接口名称：** 部屋入居履歴

**功能描述：** 获取指定部屋的所有入退寮历史记录。

**接口地址：** `/api/rooms/{roomId}/occupancy-history`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### 响应参数

```json
{
  "code": 0,
  "data": [{
    "occupancyId": "O202604001",
    "employeeId": "E001",
    "employeeName": "山田太郎",
    "moveInDate": "2026-04-01",
    "moveOutDate": null,
    "moveOutReason": null
  }]
}
```

---

## 部屋状态说明

| 状态值 | 显示名 | 说明 |
|--------|--------|------|
| VACANT | 空室 | 当前无人入住 |
| OCCUPIED | 入居中 | 当前有人入住 |
| RESERVED | 予約済 | 未来有入住预约 |

### 状态判定逻辑

```mermaid
flowchart TD
    A[指定日期的部屋] --> B{有入住记录?}
    B -->|无| V[VACANT 空室]
    B -->|有| C{当前日期在入住期间内?}
    C -->|是| O[OCCUPIED 入居中]
    C -->|否| D{有未来入住预约?}
    D -->|是| R[RESERVED 予約済]
    D -->|否| V
```
