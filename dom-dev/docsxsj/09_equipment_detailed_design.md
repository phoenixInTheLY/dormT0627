# 備品管理モジュール 詳細設計書

> 対応要件：Stage3_PRD 備品管理 | ページルート：`/equipment` | 技術スタック：Vue3 + Spring Boot + MySQL

---

## 1. モジュール概要

本モジュールは寮内備品（ベッド、机、椅子等）のマスタ情報と退去時処理を管理する。入居時備品準備管理は今回開発対象外。

### 1.1 コア機能

| 機能 | 説明 | 開発範囲 |
|------|------|------|
| 備品マスタ管理 | 備品の登録/編集/削除 | ✅ 今回開発 |
| 退去時備品処理 | 廃棄/保管/次回利用の記録 | ✅ 今回開発 |
| 保管場所管理 | 備品保管場所とステータス管理 | ✅ 今回開発 |
| 入居時備品準備 | 入居者向け備品準備管理 | ❌ 対象外 |

### 1.2 処理方式

| 方式 | 値 | 説明 |
|------|------|------|
| 廃棄 | DISPOSE | 備品を廃棄する |
| 保管 | STORE | 保管場所に保管 |
| 次回利用 | REUSE | 次回入居者用に再利用 |

---

## 2. API 設計

### 2.1 備品マスタ API

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/equipment-master` | 備品マスタ一覧 | ADMIN/MANAGER/STAFF |
| GET | `/api/equipment-master/{id}` | 備品詳細 | ADMIN/MANAGER/STAFF |
| POST | `/api/equipment-master` | 備品新規登録 | ADMIN/STAFF |
| PUT | `/api/equipment-master/{id}` | 備品編集 | ADMIN/STAFF |
| DELETE | `/api/equipment-master/{id}` | 備品削除 | ADMIN |

### 2.2 備品処理 API

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/equipment-process` | 備品処理一覧 | ADMIN/MANAGER/STAFF |
| GET | `/api/equipment-process/{id}` | 処理詳細 | ADMIN/MANAGER/STAFF |
| POST | `/api/equipment-process` | 備品処理記録新規登録 | ADMIN/STAFF |
| PUT | `/api/equipment-process/{id}` | 処理記録更新 | ADMIN/STAFF |
| GET | `/api/equipment-process/occupancy/{occupancyId}` | 退寮関連備品処理 | ADMIN/MANAGER/STAFF |

### 2.3 インタフェース詳細設計

#### POST /api/equipment-master

**Request:**
```json
{
  "equipmentName": "string (必須, 1-100文字, 例: シングルベッド)",
  "equipmentType": "string (必須, 1-50文字, 例: 家具/家電/寝具)"
}
```

#### POST /api/equipment-process

**Request:**
```json
{
  "occupancyId": "string (必須, 退寮済の入居履歴ID)",
  "equipmentId": "string (必須)",
  "processType": "DISPOSE | STORE | REUSE (必須)",
  "storageLocation": "string (processType=STORE時 必須)",
  "status": "string (必須, 例: COMPLETED/IN_PROGRESS)"
}
```

#### GET /api/equipment-process/occupancy/{occupancyId}

**Response (200):**
```json
{
  "code": 0,
  "data": [{
    "processId": "EP001", "equipmentId": "EQ001",
    "equipmentName": "シングルベッド",
    "processType": "STORE", "processTypeLabel": "保管",
    "storageLocation": "倉庫A-1", "status": "COMPLETED",
    "processedAt": "2026-06-01T10:00:00"
  }]
}
```

---

## 3. 業務フロー

### 3.1 退去時備品処理フロー

```text
退寮登録完了
  ↓
寮務員が退去備品処理を開く
  ↓
備品選択 → 処理方式選択
  ├── 廃棄: 廃棄日を記録
  ├── 保管: 保管場所 + ステータスを記録
  └── 次回利用: 次回利用可能とマーク
  ↓
処理記録を保存
  ↓
（次回入居時に備品状態を参考）
```

---

## 4. クラス設計

### 4.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `EquipmentMasterController` | `/api/equipment-master` | 備品マスタ REST API |
| `EquipmentProcessController` | `/api/equipment-process` | 備品処理 REST API |

### 4.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `EquipmentMasterService` | `listAll()` | 備品マスタ全件 |
| `EquipmentMasterService` | `create(dto)` / `update(id, dto)` / `delete(id)` | CRUD |
| `EquipmentProcessService` | `listByOccupancy(occupancyId)` | 退寮処理一覧 |
| `EquipmentProcessService` | `create(dto)` / `update(id, dto)` | 処理記録CRUD |

### 4.3 Repository

| インタフェース | メソッド | 説明 |
|------|------|------|
| `EquipmentMasterRepository` | `findByType(type)` | 種別検索 |
| `EquipmentProcessRepository` | `findByOccupancyId(occupancyId)` | 退寮処理検索 |
| `EquipmentProcessRepository` | `findByStorageLocation(location)` | 保管場所検索 |

---

## 5. データベース

> 詳細は `Data_Model_Design.md` 第7節（備品マスタ）と第8節（備品処理）を参照。

---

## 6. フロントエンド設計

### 6.1 ページコンポーネント

- `EquipmentMasterPage.vue` — 備品マスタ管理
- `EquipmentProcessPanel.vue` — 退去備品処理パネル（部屋詳細ページ内埋め込み）

### 6.2 EquipmentMasterPage 主要インタラクション

| シナリオ | 動作 |
|------|------|
| 備品リスト | テーブル：備品ID, 名称, 種別(グループ化), 操作 |
| 備品新規登録 | ダイアログ：名称 + 種別ドロップダウン/カスタム |
| 削除確認 | 「この備品に関連する処理記録がN件あります」と警告表示 |

### 6.3 EquipmentProcessPanel 主要インタラクション

| シナリオ | 動作 |
|------|------|
| 入口 | 部屋詳細ページ → 退寮後 → 「備品処理」ボタン |
| 処理方式選択 | ドロップダウン：廃棄 / 保管 / 次回利用 |
| 保管選択時 | 追加で「保管場所」入力欄（必須化） |
| 処理一覧 | テーブル：備品名 / 処理方式(カラーラベル) / 保管場所 / 状態 |
