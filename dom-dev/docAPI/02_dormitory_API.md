# 02 寮管理 API 文档

> 对应详细设计：`02_dormitory_detailed_design.md`
> 对应前端 API：`src/api/dormitory.js`
> 对应页面：`src/views/dormitory/DormitoryList.vue`、`DormitoryDetail.vue`

---

## 1. 寮一覧

**接口名称：** 寮一覧（分页+筛选）

**功能描述：** 返回寮的分页列表，支持按种别、地区、关键词筛选，包含各部屋数和空室数统计。

**接口地址：** `/api/dormitories`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| page | int | 否 | 页码（默认1） | 2 |
| size | int | 否 | 每页件数（默认10） | 20 |
| type | string | 否 | 寮种别筛选：`MALE` / `FEMALE` | MALE |
| area | string | 否 | 地区筛选：`TOKYO` / `OSAKA` | TOKYO |
| keyword | string | 否 | 关键词（寮名称/住所模糊检索） | 東京 |

### 响应参数

#### 成功响应 (200)

```json
{
  "code": 0,
  "data": {
    "total": 15,
    "items": [{
      "dormitoryId": "D001",
      "dormitoryName": "東京第一寮",
      "address": "東京都新宿区西新宿1-1-1",
      "layout": "3DK",
      "dormitoryType": "MALE",
      "dormitoryTypeLabel": "男性寮",
      "roomCount": 3,
      "vacancyCount": 1,
      "remarks": "JR新宿駅徒歩5分",
      "createdAt": "2026-01-01T00:00:00"
    }]
  }
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| data.total | int | 是 | 总记录数 | 15 |
| data.items | array | 是 | 寮列表 | |
| data.items[].dormitoryId | string | 是 | 寮ID | D001 |
| data.items[].dormitoryName | string | 是 | 寮名称 | 東京第一寮 |
| data.items[].address | string | 是 | 住所 | 東京都新宿区... |
| data.items[].layout | string | 是 | 間取り | 3DK |
| data.items[].dormitoryType | string | 是 | 寮种别（MALE/FEMALE） | MALE |
| data.items[].dormitoryTypeLabel | string | 是 | 寮种别显示名 | 男性寮 |
| data.items[].roomCount | int | 是 | 部屋数 | 3 |
| data.items[].vacancyCount | int | 是 | 空室数 | 1 |
| data.items[].remarks | string | 否 | 備考 | null |
| data.items[].createdAt | string | 是 | 作成日時 | 2026-01-01T00:00:00 |

---

## 2. 寮詳細

**接口名称：** 寮詳細

**功能描述：** 返回指定寮的详细信息，包含关联部屋列表。

**接口地址：** `/api/dormitories/{id}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### Path Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | string | 是 | 寮ID | D001 |

### 响应参数

#### 成功响应 (200)

```json
{
  "code": 0,
  "data": {
    "dormitoryId": "D001",
    "dormitoryName": "東京第一寮",
    "address": "東京都新宿区西新宿1-1-1",
    "layout": "3DK",
    "dormitoryType": "MALE",
    "dormitoryTypeLabel": "男性寮",
    "remarks": "JR新宿駅徒歩5分",
    "rooms": [
      { "roomId": "R001", "roomName": "洋室", "areaSqm": 14.5, "status": "OCCUPIED" }
    ],
    "createdAt": "2026-01-01T00:00:00",
    "updatedAt": "2026-01-01T00:00:00"
  }
}
```

---

## 3. 寮新規登録

**接口名称：** 寮新規登録

**功能描述：** 创建新寮。种别（MALE/FEMALE）必须指定，名称+住所组合必须唯一。

**接口地址：** `/api/dormitories`

**请求方式：** POST

**权限要求：** ADMIN / MANAGER

### 功能说明

```mermaid
sequenceDiagram
    participant Client as 前端
    participant Controller as DormitoryController
    participant Service as DormitoryService
    participant DB as MySQL

    Client->>Controller: POST /api/dormitories
    Controller->>Service: create(dto)
    Service->>Service: validateDormitoryType (MALE/FEMALE必须)
    Service->>DB: checkDuplicate(name, address)
    alt 重複あり
        DB-->>Service: exists
        Service-->>Controller: 409 Conflict
    else 重複なし
        Service->>DB: INSERT dormitory
        DB-->>Service: OK
        Service-->>Controller: dormitoryId
        Controller-->>Client: 201 Created
    end
```

### 请求参数

```json
{
  "dormitoryName": "東京第三寮",
  "address": "東京都渋谷区道玄坂1-2-3",
  "layout": "3DK",
  "dormitoryType": "MALE",
  "remarks": "渋谷駅徒歩7分"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| dormitoryName | string | 是 | 寮名称（1-100文字） | 東京第三寮 |
| address | string | 是 | 住所（1-255文字） | 東京都渋谷区... |
| layout | string | 是 | 間取り（例：3DK） | 3DK |
| dormitoryType | string | 是 | 寮种别：MALE / FEMALE | MALE |
| remarks | string | 否 | 備考（0-500文字） | 渋谷駅徒歩7分 |

### 响应参数

#### 成功响应 (201)

```json
{ "code": 0, "message": "寮を作成しました", "data": { "dormitoryId": "D016" } }
```

#### 错误响应 (400)

```json
{ "code": 400, "message": "寮種別は必須です" }
```

#### 错误响应 (409)

```json
{ "code": 409, "message": "同じ名称・住所の寮が既に存在します" }
```

### 业务规则

| 规则编号 | 说明 |
|----------|------|
| BR-01 | dormitoryType 必须选择 MALE 或 FEMALE，保存后不可变更 |

---

## 4. 寮編集

**接口名称：** 寮編集

**功能描述：** 编辑寮信息。⚠️ `dormitoryType` 不可变更（BR-01），即使传入也会被忽略。

**接口地址：** `/api/dormitories/{id}`

**请求方式：** PUT

**权限要求：** ADMIN / MANAGER

### 请求参数

```json
{
  "dormitoryName": "東京第一寮（改修済）",
  "address": "東京都新宿区西新宿1-1-1",
  "layout": "3LDK",
  "remarks": "2026年改修済み"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| dormitoryName | string | 否 | 寮名称 | 東京第一寮（改修済） |
| address | string | 否 | 住所 | 東京都新宿区... |
| layout | string | 否 | 間取り | 3LDK |
| remarks | string | 否 | 備考 | 2026年改修済み |

> ⚠️ `dormitoryType` 字段不可传入，后端会强制忽略。

### 响应参数

#### 成功响应 (200)

```json
{ "code": 0, "message": "寮を更新しました" }
```

#### 错误响应 (400) — 尝试变更种别

```json
{ "code": 400, "message": "寮種別は変更できません (BR-01)" }
```

---

## 5. 寮削除（逻辑删除）

**接口名称：** 寮削除

**功能描述：** 逻辑删除指定寮。如果寮下还有部屋，拒绝删除。

**接口地址：** `/api/dormitories/{id}`

**请求方式：** DELETE

**权限要求：** ADMIN

### 响应参数

#### 成功响应 (200)

```json
{ "code": 0, "message": "寮を削除しました" }
```

#### 错误响应 (409) — 有关联部屋

```json
{
  "code": 409,
  "message": "この寮には部屋が存在するため削除できません。先に部屋を削除してください",
  "data": { "roomCount": 3 }
}
```

---

## 6. 寮配下部屋一覧

**接口名称：** 寮配下部屋一覧

**功能描述：** 获取指定寮下的所有部屋及其入住状态。

**接口地址：** `/api/dormitories/{id}/rooms`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### 响应参数

```json
{
  "code": 0,
  "data": {
    "dormitoryId": "D001",
    "dormitoryName": "東京第一寮",
    "dormitoryType": "MALE",
    "rooms": [{
      "roomId": "R001", "roomName": "洋室", "areaSqm": 14.5, "capacity": 1,
      "status": "OCCUPIED", "statusLabel": "入居中",
      "currentOccupant": { "employeeId": "E001", "employeeName": "山田太郎", "moveInDate": "2026-04-01" }
    }, {
      "roomId": "R002", "roomName": "手前洋室", "areaSqm": 12.0, "capacity": 1,
      "status": "VACANT", "statusLabel": "空室"
    }]
  }
}
```

---

## 7. 寮空室概要

**接口名称：** 寮空室概要

**功能描述：** 获取指定寮的空室统计概要。

**接口地址：** `/api/dormitories/{id}/vacancy-summary`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### 响应参数

```json
{
  "code": 0,
  "data": {
    "dormitoryId": "D001",
    "totalRooms": 3,
    "occupiedRooms": 2,
    "vacantRooms": 1,
    "occupancyRate": "66.7%"
  }
}
```
