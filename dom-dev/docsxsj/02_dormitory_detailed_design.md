# 寮管理モジュール 詳細設計書

> 対応要件：BR-01, BR-02 | ページルート：`/dormitories` | 技術スタック：Vue3 + Spring Boot + MySQL

---

## 1. モジュール概要

本モジュールは約15戸の寮の基本情報（寮ID、名称、住所、間取り、寮種別、備考）を管理する。寮種別（男性寮/女性寮）はシステムの核心的な制約フィールドであり、登録後は変更不可。

### 1.1 コア機能

| 機能 | 説明 | 関連BR |
|------|------|------|
| 寮一覧照会 | 種別/地区/キーワードでの絞り込みをサポート | — |
| 寮新規登録 | 登録時に男性/女性種別の指定が必須 | BR-01 |
| 寮編集 | 種別フィールドは変更不可、他フィールドは変更可 | BR-01 |
| 寮削除 | 論理削除、関連部屋がある場合は警告 | — |
| 寮種別固定 | 保存後変更不可 | BR-01 |
| 男女混在防止 | 入居時に連動チェック | BR-02 |

### 1.2 業務ルール

| ルール | 説明 |
|------|------|
| BR-01 | 1戸は男性寮または女性寮のいずれかに固定、保存後変更不可 |
| BR-02 | 同一戸内での男女混在は禁止（入居モジュールでチェック） |

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/dormitories` | 寮一覧（ページング+絞り込み） | ADMIN/MANAGER |
| GET | `/api/dormitories/{id}` | 寮詳細 | ADMIN/MANAGER |
| POST | `/api/dormitories` | 寮新規登録 | ADMIN/MANAGER |
| PUT | `/api/dormitories/{id}` | 寮編集 | ADMIN/MANAGER |
| DELETE | `/api/dormitories/{id}` | 寮削除（論理削除） | ADMIN |
| GET | `/api/dormitories/{id}/rooms` | 寮配下部屋一覧取得 | ADMIN/MANAGER |
| GET | `/api/dormitories/{id}/vacancy-summary` | 寮の空室概要取得 | ADMIN/MANAGER |

### 2.2 インタフェース詳細設計

#### GET /api/dormitories

**Query Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| page | int | | ページ番号、デフォルト1 |
| size | int | | 1ページあたり件数、デフォルト10 |
| type | string | | 寮種別絞り込み：`MALE` / `FEMALE` |
| area | string | | 地区絞り込み：`TOKYO` / `OSAKA` |
| keyword | string | | キーワード（寮名称/住所） |

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "total": 15,
    "items": [{
      "dormitoryId": "D001", "dormitoryName": "東京第一寮",
      "address": "東京都新宿区...", "layout": "3DK",
      "dormitoryType": "MALE", "dormitoryTypeLabel": "男性寮",
      "roomCount": 3, "vacancyCount": 1,
      "remarks": null, "createdAt": "2026-01-01T00:00:00"
    }]
  }
}
```

#### POST /api/dormitories

**Request:**
```json
{
  "dormitoryName": "string (必須, 1-100文字)",
  "address": "string (必須, 1-255文字)",
  "layout": "string (必須, 例: 3DK)",
  "dormitoryType": "MALE | FEMALE (必須)",
  "remarks": "string (任意, 0-500文字)"
}
```

**バリデーションルール:**
- `dormitoryName`：1～100文字、空不可
- `address`：1～255文字
- `layout`：必須、例：`3DK`、`2LDK`
- `dormitoryType`：`MALE` または `FEMALE` が必須
- `dormitoryName` + `address` の組み合わせが一意（重複登録防止）

**Response (201):**
```json
{ "code": 0, "message": "寮を作成しました", "data": { "dormitoryId": "D016" } }
```

**Response (400) — バリデーション失敗:**
```json
{ "code": 400, "message": "寮種別は必須です" }
```

#### PUT /api/dormitories/{id}

**Request:**
```json
{
  "dormitoryName": "string", "address": "string",
  "layout": "string", "remarks": "string"
}
```

> ⚠️ `dormitoryType` はリクエストボディに含めないこと。バックエンドで強制無視。

**Response (400) — 種別変更試行:**
```json
{ "code": 400, "message": "寮種別は変更できません (BR-01)" }
```

#### DELETE /api/dormitories/{id}

**Response (200):**
```json
{ "code": 0, "message": "寮を削除しました" }
```

**Response (409) — 関連部屋あり:**
```json
{ "code": 409, "message": "この寮には部屋が存在するため削除できません。先に部屋を削除してください", "data": { "roomCount": 3 } }
```

---

## 3. 業務フロー

### 3.1 寮登録フロー

```text
フロントエンドフォーム
  ↓
DormitoryController.create()
  ↓
DormitoryService.create(dto)
  ├── validateDormitoryType(dto.type)    — MALE/FEMALE 必須
  ├── checkDuplicate(name, address)      — 名称+住所 一意チェック
  ├── Dormitory エンティティ構築
  └── DormitoryRepository.save(entity)
  ↓
dormitoryId を返却
```

### 3.2 寮種別変更阻止フロー

```text
PUT /api/dormitories/{id}
  ↓
DormitoryService.update(id, dto)
  ├── findById(id) → 既存エンティティ取得
  ├── if dto.dormitoryType != null → BusinessException("BR-01: 寮種別変更不可") をスロー
  ├── 変更許可フィールドを更新
  └── DormitoryRepository.save(entity)
```

---

## 4. クラス設計

### 4.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `DormitoryController` | `/api/dormitories` | 寮管理 REST API |

### 4.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `DormitoryService` | `list(page, size, type, area, keyword)` | ページング検索 |
| `DormitoryService` | `getById(id)` | 詳細照会 |
| `DormitoryService` | `create(dto)` | 寮新規登録（BR-01チェック） |
| `DormitoryService` | `update(id, dto)` | 寮編集（種別不変） |
| `DormitoryService` | `delete(id)` | 論理削除（関連チェック） |
| `DormitoryService` | `getVacancySummary(id)` | 空室概要取得 |

### 4.3 Repository

| インタフェース | メソッド | 説明 |
|------|------|------|
| `DormitoryRepository` | `findByType(type, pageable)` | 種別でページング |
| `DormitoryRepository` | `findByNameAndAddress(name, addr)` | 一意性チェック |
| `DormitoryRepository` | `countByType(type)` | 種別集計 |

---

## 5. データベース

> 詳細は `Data_Model_Design.md` 第1節 寮（Dormitory）テーブルを参照。

### 5.1 主要インデックス

| インデックス | フィールド | 説明 |
|------|------|------|
| PK | dormitory_id | 主キー |
| IDX_TYPE | dormitory_type | 種別絞り込み |
| UNQ_NAME_ADDR | dormitory_name, address | 一意制約（論理削除除外） |

---

## 6. フロントエンド設計

### 6.1 ページコンポーネント

- `DormitoryListPage.vue` — 寮一覧ページ
- `DormitoryFormDialog.vue` — 寮新規登録/編集ダイアログ
- `DormitoryDetailPage.vue` — 寮詳細ページ

### 6.2 DormitoryFormDialog 主要インタラクション

| シナリオ | 動作 |
|------|------|
| 新規モード | `dormitoryType` ドロップダウンで MALE/FEMALE 選択可 |
| 編集モード | `dormitoryType` は読み取り専用ラベル表示、変更不可 |
| 送信前 | フロントエンドで名称/住所/種別の必須チェック |
| 保存成功 | ダイアログを閉じ、一覧をリフレッシュ |

### 6.3 DormitoryListPage 絞り込みエリア

- 種別ドロップダウン：`全部 / 男性寮 / 女性寮`
- 地区ドロップダウン：`全部 / 東京 / 大阪`
- キーワード入力：寮名称/住所のあいまい検索
- テーブル列：寮ID, 寮名称, 種別(カラーラベル), 住所, 間取り, 部屋数, 空き室数, 操作
