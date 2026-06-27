# Excel データ取込モジュール 詳細設計書

> 対応要件：Stage3_PRD Excelデータ取込 | ページルート：`/import` | 技術スタック：Vue3 + Spring Boot + MySQL + Apache POI

---

## 1. モジュール概要

本モジュールは現行の Excel 管理データをシステムに取り込む。対象データは寮マスタ、部屋情報、入居履歴、初回利用日、寮費情報（参考値）の5種類。取込前にフィールドマッピング・必須漏れチェック・形式不正チェックを実行し、エラー一覧を表示した上で確認後取込を行う。

### 1.1 コア機能

| 機能 | 説明 |
|------|------|
| Excel アップロード | .xlsx ファイルアップロード（最大10MB） |
| フィールドマッピング | Excel列 → システムフィールドの自動/手動マッピング |
| 必須チェック | 必須項目の漏れ検出 |
| 形式チェック | 日付形式/数値範囲/列挙値の妥当性検証 |
| エラー一覧 | 行番号付きエラー一覧表示 |
| 取込プレビュー | 先頭10行のプレビュー表示 |
| 確認取込 | 全件 or エラー除外件の一括取込 |
| ロールバック | 取込失敗時の全件ロールバック |

### 1.2 対象データ種別

| 種別 | シート名（推奨） | 説明 |
|------|------|------|
| DORMITORY | 寮マスタ | 寮ID、名称、住所、間取り、寮種別 |
| ROOM | 部屋情報 | 部屋ID、寮ID、名称、面積、定員 |
| OCCUPANCY | 入居履歴 | 社員ID、寮ID、部屋ID、入寮日、退寮日、初回利用日 |
| FIRST_USE | 初回利用日 | 社員ID、初回利用日 |
| FEE | 寮費情報 | 社員ID、対象年月、金額（参考値） |

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| POST | `/api/import/upload` | Excel ファイルアップロード | ADMIN |
| GET | `/api/import/preview/{importId}` | 取込データプレビュー | ADMIN |
| POST | `/api/import/validate/{importId}` | バリデーション実行 | ADMIN |
| GET | `/api/import/errors/{importId}` | エラー一覧取得 | ADMIN |
| POST | `/api/import/confirm/{importId}` | 取込確認実行 | ADMIN |
| GET | `/api/import/history` | 取込履歴 | ADMIN |
| GET | `/api/import/template/{type}` | 取込テンプレートダウンロード | ADMIN |

### 2.2 インタフェース詳細設計

#### POST /api/import/upload

**Request:** `multipart/form-data`
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| file | File | ✅ | .xlsx ファイル（最大10MB） |
| dataType | string | ✅ | `DORMITORY` / `ROOM` / `OCCUPANCY` / `FIRST_USE` / `FEE` |

**Response (200):**
```json
{
  "code": 0, "message": "ファイルをアップロードしました",
  "data": {
    "importId": "IMP202606001", "fileName": "寮マスタ_2026.xlsx",
    "dataType": "DORMITORY", "totalRows": 15,
    "status": "UPLOADED", "uploadedAt": "2026-06-06T10:00:00"
  }
}
```

#### POST /api/import/validate/{importId}

**Request (任意のフィールドマッピング):**
```json
{ "columnMapping": { "dormitoryName": "A", "address": "B", "layout": "C", "dormitoryType": "D" } }
```

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "importId": "IMP202606001", "status": "VALIDATED",
    "totalRows": 15, "validRows": 13, "errorRows": 2, "warningRows": 1,
    "errors": [
      { "row": 5, "field": "dormitoryType", "value": "不明", "message": "寮種別は MALE または FEMALE である必要があります" },
      { "row": 12, "field": "address", "value": "", "message": "住所は必須です" }
    ]
  }
}
```

#### POST /api/import/confirm/{importId}

**Request:**
```json
{ "skipErrors": true, "errorRowNumbers": [5, 12] }
```

**Response (200):**
```json
{
  "code": 0, "message": "インポートが完了しました",
  "data": {
    "importId": "IMP202606001", "status": "COMPLETED",
    "totalRows": 15, "importedRows": 13, "skippedRows": 2
  }
}
```

---

## 3. コアロジック

### 3.1 取込処理フロー

```text
1. アップロード
   POST /api/import/upload
   → ファイル保存 → importId 発行
   → 自動カラムマッピング（ヘッダー行解析）

2. バリデーション
   POST /api/import/validate/{importId}
   → 全行チェック:
     ├── 必須項目漏れ
     ├── データ型チェック（日付/数値）
     ├── 列挙値チェック（MALE/FEMALE, JP_REGULAR/...）
     └── ビジネスルール簡易チェック
   → エラー一覧生成

3. プレビュー（任意）
   GET /api/import/preview/{importId}

4. 確認取込
   POST /api/import/confirm/{importId}
   → 正常行のみ一括 INSERT（@Transactional）
   → エラー発生時は全件ロールバック
   → 操作ログ記録
```

### 3.2 ロールバック機構

```java
@Transactional
public ImportResult confirmImport(String importId, List<Integer> skipRows) {
    try {
        List<ImportRow> validRows = getValidRows(importId, skipRows);
        for (ImportRow row : validRows) { processRow(row); }
        auditLogService.recordImport(importId, validRows.size(), 0);
        return ImportResult.success(validRows.size());
    } catch (Exception e) {
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        throw new ImportException("インポートに失敗しました: " + e.getMessage());
    }
}
```

---

## 4. クラス設計

### 4.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `ImportController` | `/api/import` | Excel取込 REST API |

### 4.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `ImportService` | `upload(file, dataType)` | アップロード+初期解析 |
| `ImportService` | `validate(importId, columnMapping)` | バリデーション |
| `ImportService` | `preview(importId, rows)` | プレビュー |
| `ImportService` | `confirm(importId, skipRows)` | 確認取込（@Transactional） |
| `ImportService` | `getErrors(importId)` | エラーリスト取得 |
| `ImportService` | `getHistory(page, size)` | 取込履歴 |

### 4.3 バリデータ

| クラス名 | メソッド | 説明 |
|------|------|------|
| `ImportValidator` | `validateRequired(...)` | 必須チェック |
| `ImportValidator` | `validateDateFormat(...)` | 日付形式チェック |
| `ImportValidator` | `validateEnum(...)` | 列挙値チェック |
| `ImportValidator` | `validateNumericRange(...)` | 数値範囲チェック |
| `ImportValidator` | `validateDuplicate(...)` | 重複チェック |

---

## 5. データベース

### 5.1 import_history（取込履歴テーブル）

| フィールド | 型 | 必須 | 説明 |
|------|------|------|------|
| import_id | VARCHAR(32) | ✅ | 取込ID、PK |
| file_name | VARCHAR(255) | ✅ | ファイル名 |
| data_type | ENUM('DORMITORY','ROOM','OCCUPANCY','FIRST_USE','FEE') | ✅ | データ種別 |
| total_rows | INT | ✅ | 総行数 |
| imported_rows | INT | | 取込成功行数 |
| error_rows | INT | | エラー行数 |
| status | ENUM('UPLOADED','VALIDATING','VALIDATED','IMPORTING','COMPLETED','FAILED') | ✅ | 状態 |
| error_detail | JSON | | エラー詳細 |
| operator | VARCHAR(100) | ✅ | 操作者 |

---

## 6. フロントエンド設計

### 6.1 ページコンポーネント

- `ImportPage.vue` — Excel取込メインページ
- `ImportUploadStep.vue` — ステップ1：ファイルアップロード
- `ImportMappingStep.vue` — ステップ2：フィールドマッピング
- `ImportValidateStep.vue` — ステップ3：バリデーション結果
- `ImportConfirmStep.vue` — ステップ4：取込確認実行

### 6.2 取込ウィザードステップ

| ステップ | 内容 | 主要インタラクション |
|------|------|------|
| 1. アップロード | データ種別選択 + .xlsxアップロード | ドラッグ&ドロップ、テンプレートDLリンク |
| 2. マッピング | Excel列 ↔ システムフィールド | 自動マッチ+手動調整ドロップダウン |
| 3. 検証 | バリデーション実行、エラー一覧表示 | エラー行ハイライト、スキップチェック |
| 4. 確認 | データプレビュー、取込実行 | 「取込実行」ボタン、プログレスバー |

### 6.3 エラー表示形式

```
❌ 行5: 寮種別「不明」→ MALE または FEMALE を指定してください
❌ 行12: 住所が空白です（必須項目）
⚠️ 行8: 備考が500文字を超えています（自動切捨て）
```
