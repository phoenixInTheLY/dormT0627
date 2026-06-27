# 07 空き室管理 API 文档

> 对应详细设计：`07_vacancy_detailed_design.md`
> 对应前端 API：`src/api/vacancy.js`
> 对应页面：`src/views/vacancy/VacancyList.vue`

---

## 1. 空室一覧

**接口名称：** 空室一覧

**功能描述：** 返回所有寮的空室信息，支持按性别和地区筛选。空室定义为：无入住记录，或退寮日后且无未来入住预约的部屋。

**接口地址：** `/api/vacancies`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| gender | string | 否 | 入住希望者性别过滤：`MALE` / `FEMALE` | MALE |
| area | string | 否 | 地区：`TOKYO` / `OSAKA` | TOKYO |
| dormitoryType | string | 否 | 寮种别（与gender联动时可省略） | MALE |

### 响应参数

```json
{
  "code": 0,
  "data": {
    "totalVacancies": 12,
    "maleVacancies": 5,
    "femaleVacancies": 7,
    "dormitories": [{
      "dormitoryId": "D001",
      "dormitoryName": "東京第一寮",
      "dormitoryType": "MALE",
      "totalRooms": 3,
      "vacantRooms": 1,
      "rooms": [{
        "roomId": "R001",
        "roomName": "洋室",
        "areaSqm": 14.5,
        "status": "OCCUPIED",
        "statusLabel": "入居中",
        "currentOccupant": "山田太郎",
        "moveInDate": "2026-04-01"
      }, {
        "roomId": "R002",
        "roomName": "手前洋室",
        "areaSqm": 12.0,
        "status": "VACANT",
        "statusLabel": "空室"
      }]
    }]
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data.totalVacancies | int | 总空室数 |
| data.maleVacancies | int | 男性寮空室数 |
| data.femaleVacancies | int | 女性寮空室数 |
| data.dormitories | array | 寮列表（含部屋详情） |
| data.dormitories[].dormitoryId | string | 寮ID |
| data.dormitories[].totalRooms | int | 总室数 |
| data.dormitories[].vacantRooms | int | 空室数 |
| data.dormitories[].rooms[].status | string | VACANT / OCCUPIED / RESERVED |

---

## 2. 指定寮の空室一覧

**接口名称：** 指定寮の空室一覧

**接口地址：** `/api/vacancies/dormitory/{dormitoryId}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

---

## 3. 空室統計

**接口名称：** 空室統計

**功能描述：** 返回全局空室统计数据，用于 Dashboard 展示。

**接口地址：** `/api/vacancies/stats`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### 响应参数

```json
{
  "code": 0,
  "data": {
    "totalRooms": 45,
    "occupiedRooms": 33,
    "vacantRooms": 12,
    "occupancyRate": "73.3%",
    "byType": {
      "MALE": { "total": 21, "vacant": 5, "occupied": 16 },
      "FEMALE": { "total": 24, "vacant": 7, "occupied": 17 }
    },
    "byArea": {
      "TOKYO": { "total": 30, "vacant": 8 },
      "OSAKA": { "total": 15, "vacant": 4 }
    }
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data.totalRooms | int | 总室数 |
| data.occupiedRooms | int | 入住中室数 |
| data.vacantRooms | int | 空室数 |
| data.occupancyRate | string | 入住率 |
| data.byType | object | 按寮种别统计 |
| data.byArea | object | 按地区统计 |

---

## 4. 部屋空室状態チェック

**接口名称：** 部屋空室状態チェック

**功能描述：** 检查指定部屋当前是否为空室。

**接口地址：** `/api/vacancies/check/{roomId}`

**请求方式：** GET

**权限要求：** ADMIN / MANAGER

### 响应参数

```json
{
  "code": 0,
  "data": {
    "roomId": "R001",
    "isVacant": false,
    "status": "OCCUPIED",
    "currentOccupant": "山田太郎"
  }
}
```

---

## 空室判定算法 (BR-09)

```mermaid
flowchart TD
    A[指定日期的部屋] --> B{有入住记录?}
    B -->|无| VACANT[✅ 空室]
    B -->|有| C{指定日期在入住期间内?}
    C -->|是| OCCUPIED[❌ 入居中]
    C -->|否| D{有未来入住预约?}
    D -->|是| RESERVED[❌ 予約済]
    D -->|否| VACANT
```

### 判定条件

| 条件 | 结果 |
|------|------|
| 无入住履历 | VACANT |
| move_in_date ≤ targetDate AND (move_out_date IS NULL OR move_out_date ≥ targetDate) | OCCUPIED |
| move_in_date > targetDate | RESERVED |
| move_out_date < targetDate AND 无未来预约 | VACANT |

### 业务规则

| 规则编号 | 说明 |
|----------|------|
| BR-09 | 空室 = 无入住履历 OR (退寮日后 AND 无下次入住预约) |
