# 社員管理モジュール 詳細設計書

> 対応要件：Stage2 Persona B/C, Stage3 管理対象区分 | 技術スタック：Vue3 + Spring Boot + MySQL

---

## 1. モジュール概要

本モジュールはシステム内の入居者（社員）の基本情報を管理する。社員区分は日本社員（正社員/契約社員）と中国出張社員を含む。性別フィールドは入居時の性別制約チェックの重要な判断基準となる。

### 1.1 コア機能

| 機能 | 説明 |
|------|------|
| 社員一覧 | ページング検索、区分/性別/キーワード絞り込み対応 |
| 社員新規登録 | 社員基本情報の登録 |
| 社員編集 | 社員情報の変更 |
| 社員検索 | 入居登録時の高速社員検索 |
| 区分管理 | 日本社員（正社員/契約社員）vs 中国出張社員 |

### 1.2 社員区分説明

| 区分値 | 表示名 | 初回利用日対象 | 説明 |
|------|------|------|------|
| JP_REGULAR | 日本正社員 | ✅ 対象 | 正社員 |
| JP_CONTRACT | 日本契約社員 | ✅ 対象 | 契約社員 |
| CN_BUSINESS | 中国出張社員 | ❌ 対象外 | 短期・中長期出張者 |

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/employees` | 社員一覧（ページング+絞り込み） | ADMIN/MANAGER/HR |
| GET | `/api/employees/{id}` | 社員詳細 | ADMIN/MANAGER/HR |
| POST | `/api/employees` | 社員新規登録 | ADMIN/HR |
| PUT | `/api/employees/{id}` | 社員編集 | ADMIN/HR |
| DELETE | `/api/employees/{id}` | 社員削除（論理削除） | ADMIN |
| GET | `/api/employees/search` | 高速検索（入居登録用） | ADMIN/MANAGER |
| GET | `/api/employees/deleted` | 削除済み社員一覧（回收站） | ADMIN |
| PUT | `/api/employees/{id}/restore` | 社員復元（is_deleted=0） | ADMIN |

### 2.2 インタフェース詳細設計

#### GET /api/employees

**Query Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| page | int | | ページ番号 |
| size | int | | 1ページあたり件数 |
| employeeType | string | | `JP_REGULAR` / `JP_CONTRACT` / `CN_BUSINESS` |
| gender | string | | `MALE` / `FEMALE` |
| keyword | string | | 社員ID/氏名あいまい検索 |

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "total": 120,
    "items": [{
      "employeeId": "E001", "employeeName": "山田太郎",
      "employeeType": "JP_REGULAR", "employeeTypeLabel": "日本正社員",
      "gender": "MALE", "genderLabel": "男性",
      "hasFirstUseDate": true, "firstUseDate": "2024-04-01",
      "currentStatus": "入居中", "createdAt": "2024-01-01T00:00:00"
    }]
  }
}
```

#### POST /api/employees

**Request:**
```json
{
  "employeeId": "string (必須, 社員番号)",
  "employeeName": "string (必須, 1-100文字)",
  "employeeType": "JP_REGULAR | JP_CONTRACT | CN_BUSINESS (必須)",
  "gender": "MALE | FEMALE (必須)"
}
```

#### GET /api/employees/search

**Query Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| q | string | ✅ | 検索キーワード(社員ID/氏名、2文字以上) |
| limit | int | | 返却件数上限、デフォルト10 |

#### GET /api/employees/deleted

**Query Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| page | int | | ページ番号、デフォルト1 |
| size | int | | 1ページあたり件数、デフォルト10 |

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "total": 3,
    "items": [{
      "employeeId": "E005", "employeeName": "田中真由美",
      "employeeType": "JP_REGULAR", "employeeTypeLabel": "日本正社員",
      "gender": "FEMALE", "genderLabel": "女性",
      "currentStatus": "削除済み", "createdAt": "2024-01-01T00:00:00"
    }]
  }
}
```

#### PUT /api/employees/{id}/restore

**Path Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| id | string | ✅ | 復元対象の社員ID |

**Response (200):**
```json
{ "code": 0, "message": "社員を復元しました" }
```

**Error (404):** 社員IDが存在しない、または削除済みでない場合。

---

## 3. クラス設計

### 3.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `EmployeeController` | `/api/employees` | 社員管理 REST API |

### 3.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `EmployeeService` | `list(...)` | ページング検索 |
| `EmployeeService` | `getById(employeeId)` | 詳細照会+入居状態 |
| `EmployeeService` | `create(dto)` | 社員新規登録 |
| `EmployeeService` | `update(employeeId, dto)` | 社員編集 |
| `EmployeeService` | `delete(employeeId)` | 論理削除 |
| `EmployeeService` | `search(keyword, limit)` | 高速検索 |
| `EmployeeService` | `isJapanEmployee(employeeId)` | 日本社員判定 |
| `EmployeeService` | `listDeleted(page, size)` | 削除済み社員一覧 |
| `EmployeeService` | `restore(employeeId)` | 社員復元（is_deleted=0） |

### 3.3 Repository

| インタフェース | メソッド | 説明 |
|------|------|------|
| `EmployeeRepository` | `findByEmployeeId(employeeId)` | 社員ID検索 |
| `EmployeeRepository` | `findByType(type, pageable)` | 区分別ページング |
| `EmployeeRepository` | `searchByKeyword(keyword, pageable)` | キーワード検索 |
| `EmployeeRepository` | `selectDeleted(offset, size)` | 削除済み社員ページング |
| `EmployeeRepository` | `restoreById(employeeId)` | 社員復元 |

### 3.4 回收站（削除済み管理）

| 項目 | 説明 |
|------|------|
| トリガー | 社員一覧ページの「削除済み/有効」切换开关 |
| 表示内容 | is_deleted=1 の社員（社員ID、氏名、区分、性別） |
| 操作 | 「復元」ボタン → PUT /api/employees/{id}/restore |
| 制約 | ADMIN 権限のみ操作可能 |

---

## 4. データベース

> 詳細は `Data_Model_Design.md` 第3節 社員（Employee）テーブルを参照。

---

## 5. フロントエンド設計

### 5.1 ページコンポーネント

- `EmployeeListPage.vue` — 社員一覧
- `EmployeeFormDialog.vue` — 社員新規登録/編集
- `EmployeeSearchSelect.vue` — 入居登録用社員検索コンポーネント

### 5.2 EmployeeSearchSelect 主要インタラクション

| シナリオ | 動作 |
|------|------|
| 検索入力 | ≥2文字入力でAPI検索をトリガー |
| 社員選択 | 氏名/性別/区分情報を自動入力 |
| 選択後 | 性別制約チェックを自動トリガー（寮種別と比較） |

### 5.3 EmployeeListPage 絞り込みエリア

- 区分：`全部 / 日本正社員 / 日本契約社員 / 中国出張社員`
- 性別：`全部 / 男性 / 女性`
- キーワード：社員ID / 氏名
- 切替スイッチ：`有効 / 削除済み` — 削除済みモード時は絞り込み非表示
- テーブル列：社員ID, 氏名, 区分(カラーラベル), 性別, 初回利用日, 現在状態, 操作

### 5.4 回收站モード（削除済み表示）

| 項目 | 内容 |
|------|------|
| 切替方法 | ヘッダー部の「有効⇔削除済み」スイッチ |
| 表示データ | `GET /api/employees/deleted` で取得 |
| 操作 | 「復元」ボタン → `PUT /api/employees/{id}/restore` |
| 復元後 | 自動的に有効一覧へ戻る |

### 5.3 EmployeeListPage 絞り込みエリア

- 区分：`全部 / 日本正社員 / 日本契約社員 / 中国出張社員`
- 性別：`全部 / 男性 / 女性`
- キーワード：社員ID / 氏名
- テーブル列：社員ID, 氏名, 区分(カラーラベル), 性別, 初回利用日, 現在状態, 操作
