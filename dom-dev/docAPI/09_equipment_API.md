# 09 備品管理 API 文档

> 对应详细设计：`09_equipment_detailed_design.md`
> 对应前端 API：`src/api/equipment.js`
> 对应页面：`src/views/equipment/EquipmentList.vue`

---

## 一、備品マスタ API

### 1. 備品マスタ一覧

**接口名称：** 備品マスタ一覧

**功能描述：** 返回全備品マスタ列表。

**接口地址：** `/api/equipment-master`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / STAFF

#### 响应参数

```json
{
  "code": 0,
  "data": [{
    "equipmentId": "EQ001",
    "equipmentName": "シングルベッド",
    "equipmentType": "家具",
    "createdAt": "2026-01-01T00:00:00"
  }]
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data[].equipmentId | string | 備品ID |
| data[].equipmentName | string | 備品名称 |
| data[].equipmentType | string | 備品種別（家具/家電/寝具等） |

---

### 2. 備品詳細

**接口名称：** 備品詳細

**接口地址：** `/api/equipment-master/{id}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / STAFF

---

### 3. 備品新規登録

**接口名称：** 備品新規登録

**接口地址：** `/api/equipment-master`

**请求方式：** POST

**权限要求：** ADMIN / STAFF

#### 请求参数

```json
{
  "equipmentName": "シングルベッド",
  "equipmentType": "家具"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| equipmentName | string | 是 | 備品名称（1-100文字） | シングルベッド |
| equipmentType | string | 是 | 備品種別（1-50文字） | 家具 |

#### 响应参数

```json
{ "code": 0, "message": "備品を作成しました", "data": { "equipmentId": "EQ006" } }
```

---

### 4. 備品編集

**接口名称：** 備品編集

**接口地址：** `/api/equipment-master/{id}`

**请求方式：** PUT

**权限要求：** ADMIN / STAFF

---

### 5. 備品削除

**接口名称：** 備品削除

**接口地址：** `/api/equipment-master/{id}`

**请求方式：** DELETE

**权限要求：** ADMIN

---

## 二、備品処理 API

### 6. 備品処理一覧

**接口名称：** 備品処理一覧

**接口地址：** `/api/equipment-process`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / STAFF

---

### 7. 備品処理詳細

**接口名称：** 備品処理詳細

**接口地址：** `/api/equipment-process/{id}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / STAFF

---

### 8. 備品処理記録登録

**接口名称：** 備品処理記録登録

**功能描述：** 登记退去时的备品处理记录。关联退寮済的入住记录。

**接口地址：** `/api/equipment-process`

**请求方式：** POST

**权限要求：** ADMIN / STAFF

#### 请求参数

```json
{
  "occupancyId": "O202603001",
  "equipmentId": "EQ001",
  "processType": "STORE",
  "storageLocation": "倉庫A-1",
  "status": "COMPLETED"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| occupancyId | string | 是 | 退寮済入住履历ID | O202603001 |
| equipmentId | string | 是 | 備品ID | EQ001 |
| processType | string | 是 | DISPOSE / STORE / REUSE | STORE |
| storageLocation | string | 条件必填 | 保管場所（processType=STORE時必須） | 倉庫A-1 |
| status | string | 是 | COMPLETED / IN_PROGRESS | COMPLETED |

#### 処理方式说明

| 方式值 | 显示名 | 说明 |
|--------|--------|------|
| DISPOSE | 廃棄 | 備品を廃棄する |
| STORE | 保管 | 保管場所に保管 |
| REUSE | 次回利用 | 次回入居者用に再利用 |

---

### 9. 備品処理更新

**接口名称：** 備品処理更新

**接口地址：** `/api/equipment-process/{id}`

**请求方式：** PUT

**权限要求：** ADMIN / STAFF

---

### 10. 退寮関連備品処理

**接口名称：** 退寮関連備品処理

**功能描述：** 获取指定退寮记录关联的全部备品处理记录。

**接口地址：** `/api/equipment-process/occupancy/{occupancyId}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER / STAFF

#### 响应参数

```json
{
  "code": 0,
  "data": [{
    "processId": "EP001",
    "equipmentId": "EQ001",
    "equipmentName": "シングルベッド",
    "processType": "STORE",
    "processTypeLabel": "保管",
    "storageLocation": "倉庫A-1",
    "status": "COMPLETED",
    "processedAt": "2026-06-01T10:00:00"
  }]
}
```

---

## 退去時備品処理フロー

```mermaid
flowchart TD
    A[退寮登録完了] --> B[寮務員が退去備品処理を開く]
    B --> C[備品選択]
    C --> D{処理方式選択}
    D -->|DISPOSE| E[廃棄日を記録]
    D -->|STORE| F[保管場所 + ステータスを記録]
    D -->|REUSE| G[次回利用可能とマーク]
    E --> H[処理記録保存]
    F --> H
    G --> H
    H --> I[次回入居時に備品状態を参考]
```
