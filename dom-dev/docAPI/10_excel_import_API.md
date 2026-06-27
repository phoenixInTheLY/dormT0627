# 10 Excel データ取込 API 文档

> 对应详细设计：`10_excel_import_detailed_design.md`
> 对应前端 API：`src/api/importExcel.js`
> 对应页面：`src/views/importExcel/ImportPage.vue`

---

## 取込ウィザード流程

```mermaid
flowchart LR
    S1[Step1: アップロード] --> S2[Step2: マッピング]
    S2 --> S3[Step3: バリデーション]
    S3 --> S4[Step4: 取込確認実行]
```

| 步骤 | API | 说明 |
|------|-----|------|
| 1 | `POST /api/import/upload` | 文件上传 + 初始解析 |
| 2 | （前端手动映射） | 可选 `POST /api/import/validate` 传入 columnMapping |
| 3 | `POST /api/import/validate/{importId}` | 校验执行 |
| 4 | `POST /api/import/confirm/{importId}` | 确认导入 |

---

## 1. Excel ファイルアップロード

**接口名称：** Excel ファイルアップロード

**功能描述：** 上传 .xlsx 文件，自动解析表头和列映射。支持 5 种数据类型。

**接口地址：** `/api/import/upload`

**请求方式：** POST

**权限要求：** ADMIN

**Content-Type：** `multipart/form-data`

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| file | File | 是 | .xlsx 文件（最大 10MB） | 寮マスタ_2026.xlsx |
| dataType | string | 是 | 数据种别 | DORMITORY |

### 数据种别

| 种别值 | 说明 | 推荐 Sheet 名 |
|--------|------|--------------|
| DORMITORY | 寮マスタ | 寮マスタ |
| ROOM | 部屋情報 | 部屋情報 |
| OCCUPANCY | 入居履歴 | 入居履歴 |
| FIRST_USE | 初回利用日 | 初回利用日 |
| FEE | 寮費情報 | 寮費情報 |

### 响应参数

```json
{
  "code": 0,
  "message": "ファイルをアップロードしました",
  "data": {
    "importId": "IMP202606001",
    "fileName": "寮マスタ_2026.xlsx",
    "dataType": "DORMITORY",
    "totalRows": 15,
    "status": "UPLOADED",
    "uploadedAt": "2026-06-06T10:00:00"
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data.importId | string | 取込任务ID（后续步骤使用） |
| data.fileName | string | 文件名 |
| data.dataType | string | 数据种别 |
| data.totalRows | int | 总行数 |
| data.status | string | UPLOADED |

---

## 2. 取込データプレビュー

**接口名称：** 取込データプレビュー

**功能描述：** 预览上传文件的前 N 行解析结果。

**接口地址：** `/api/import/preview/{importId}`

**请求方式：** GET

**权限要求：** ADMIN

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| rows | int | 否 | 预览行数（默认10） | 20 |

### 响应参数

```json
{
  "code": 0,
  "data": {
    "columns": ["dormitoryName", "address", "layout", "dormitoryType"],
    "rows": [
      { "dormitoryName": "東京第一寮", "address": "東京都新宿区...", "layout": "3DK", "dormitoryType": "MALE" }
    ]
  }
}
```

---

## 3. バリデーション実行

**接口名称：** バリデーション実行

**功能描述：** 对上传数据执行全量校验（必须检查、类型检查、枚举检查、业务规则简易检查）。

**接口地址：** `/api/import/validate/{importId}`

**请求方式：** POST

**权限要求：** ADMIN

### 请求参数（可选列映射）

```json
{
  "columnMapping": {
    "dormitoryName": "A",
    "address": "B",
    "layout": "C",
    "dormitoryType": "D"
  }
}
```

### 响应参数

```json
{
  "code": 0,
  "data": {
    "importId": "IMP202606001",
    "status": "VALIDATED",
    "totalRows": 15,
    "validRows": 13,
    "errorRows": 2,
    "warningRows": 1,
    "errors": [
      { "row": 5, "field": "dormitoryType", "value": "不明", "message": "寮種別は MALE または FEMALE である必要があります" },
      { "row": 12, "field": "address", "value": "", "message": "住所は必須です" }
    ],
    "warnings": [
      { "row": 8, "field": "remarks", "message": "備考が500文字を超えています（自動切捨て）" }
    ]
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data.validRows | int | 校验通过行数 |
| data.errorRows | int | 错误行数 |
| data.errors[].row | int | 错误行号 |
| data.errors[].field | string | 错误字段 |
| data.errors[].value | string | 实际值 |
| data.errors[].message | string | 错误说明 |

---

## 4. エラー一覧取得

**接口名称：** エラー一覧取得

**接口地址：** `/api/import/errors/{importId}`

**请求方式：** GET

**权限要求：** ADMIN

---

## 5. 取込確認実行 ⭐

**接口名称：** 取込確認実行

**功能描述：** 执行数据导入。仅导入校验通过的行，异常时全件回滚（@Transactional）。

**接口地址：** `/api/import/confirm/{importId}`

**请求方式：** POST

**权限要求：** ADMIN

### 请求参数

```json
{
  "skipErrors": true,
  "errorRowNumbers": [5, 12]
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| skipErrors | boolean | 是 | 是否跳过错误行 |
| errorRowNumbers | array | 否 | 要跳过的行号列表 |

### 响应参数

```json
{
  "code": 0,
  "message": "インポートが完了しました",
  "data": {
    "importId": "IMP202606001",
    "status": "COMPLETED",
    "totalRows": 15,
    "importedRows": 13,
    "skippedRows": 2
  }
}
```

### 功能说明

```mermaid
sequenceDiagram
    participant Client as 前端
    participant Controller as ImportController
    participant Service as ImportService
    participant DB as MySQL

    Client->>Controller: POST /api/import/confirm/{importId}
    Controller->>Service: confirmImport(importId, skipRows)
    
    Service->>Service: @Transactional BEGIN
    
    loop 每个有效行
        Service->>DB: INSERT/UPDATE 目标表
    end
    
    alt 全部成功
        Service->>DB: INSERT import_history (COMPLETED)
        Service->>DB: COMMIT
        Service-->>Controller: ImportResult.success
    else 异常发生
        Service->>DB: ROLLBACK (全件)
        Service->>DB: UPDATE import_history (FAILED)
        Service-->>Controller: ImportException
    end
    
    Controller-->>Client: 200 / 500
```

---

## 6. 取込履歴

**接口名称：** 取込履歴

**接口地址：** `/api/import/history`

**请求方式：** GET

**权限要求：** ADMIN

### Query Parameters

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页件数 |

---

## 7. 取込テンプレートダウンロード

**接口名称：** 取込テンプレートダウンロード

**功能描述：** 下载各数据类型的 Excel 导入模板。

**接口地址：** `/api/import/template/{type}`

**请求方式：** GET

**权限要求：** ADMIN

### Path Parameters

| 参数名 | 说明 |
|-------|------|
| type | DORMITORY / ROOM / OCCUPANCY / FIRST_USE / FEE |

---

## 导入状态机

```mermaid
stateDiagram-v2
    [*] --> UPLOADED
    UPLOADED --> VALIDATING
    VALIDATING --> VALIDATED
    VALIDATED --> IMPORTING
    IMPORTING --> COMPLETED
    IMPORTING --> FAILED
    UPLOADED --> UPLOADED: 重新上传
    FAILED --> VALIDATING: 修正后再校验
```

## 校验规则

| 校验类型 | 说明 |
|----------|------|
| 必须检查 | 必填字段不能为空 |
| 类型检查 | 日期格式 YYYY-MM-DD、数值范围 |
| 枚举检查 | MALE/FEMALE, JP_REGULAR/JP_CONTRACT/CN_BUSINESS 等 |
| 重复检查 | 名称+地址组合唯一性等 |
