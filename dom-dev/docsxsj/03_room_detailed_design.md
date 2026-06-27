# 部屋管理モジュール 詳細設計書

> 対応要件：Stage3_PRD 部屋管理 | ページルート：`/rooms/{roomId}` | 技術スタック：Vue3 + Spring Boot + MySQL

---

## 1. モジュール概要

本モジュールは各寮配下の部屋情報を管理する。約15戸 × 最大3部屋 = 最大45部屋。定員は原則1名。部屋情報は名称、面積（㎡）、定員等を含み、入居履歴の基礎エンティティとなる。

### 1.1 コア機能

| 機能 | 説明 |
|------|------|
| 部屋一覧 | 寮IDで部屋リストを表示 |
| 部屋新規登録 | 指定寮に部屋を追加（名称/面積/定員） |
| 部屋編集 | 部屋名称/面積/定員を変更 |
| 部屋削除 | 論理削除（入居履歴がある場合は警告） |
| 部屋状態照会 | 空室/入居中状態をリアルタイム表示 |

### 1.2 業務ルール

| ルール | 説明 |
|------|------|
| 定員原則 | 1名（設定変更可、デフォルト1） |
| 所属寮 | 既存寮への関連付けが必須 |
| 削除制限 | 関連入居履歴がある場合は削除不可 |

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/dormitories/{dormitoryId}/rooms` | 指定寮の部屋一覧 | ADMIN/MANAGER |
| GET | `/api/rooms/{roomId}` | 部屋詳細 | ADMIN/MANAGER |
| POST | `/api/rooms` | 部屋新規登録 | ADMIN/MANAGER |
| PUT | `/api/rooms/{roomId}` | 部屋編集 | ADMIN/MANAGER |
| DELETE | `/api/rooms/{roomId}` | 部屋削除 | ADMIN |
| GET | `/api/rooms/{roomId}/occupancy-history` | 部屋の入居履歴 | ADMIN/MANAGER |

### 2.2 インタフェース詳細設計

#### POST /api/rooms

**Request:**
```json
{
  "dormitoryId": "string (必須)",
  "roomName": "string (必須, 1-50文字, 例: 洋室/手前洋室)",
  "areaSqm": "number (必須, >0, 例: 12.5)",
  "capacity": "integer (必須, デフォルト1, 最大4)"
}
```

**バリデーションルール:**
- `dormitoryId`：dormitory テーブルに存在すること
- `roomName`：1～50文字；同一寮内で名称重複不可
- `areaSqm`：> 0、小数点1桁
- `capacity`：1～4（現段階では最大4）

**Response (201):**
```json
{ "code": 0, "message": "部屋を作成しました", "data": { "roomId": "R001" } }
```

**Response (409) — 名称重複:**
```json
{ "code": 409, "message": "この寮内に同名の部屋が既に存在します" }
```

#### GET /api/dormitories/{dormitoryId}/rooms

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "dormitoryId": "D001", "dormitoryName": "東京第一寮", "dormitoryType": "MALE",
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

## 3. クラス設計

### 3.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `RoomController` | `/api/rooms` | 部屋管理 REST API |

### 3.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `RoomService` | `listByDormitory(dormitoryId)` | 寮別部屋照会+リアルタイム状態 |
| `RoomService` | `getById(roomId)` | 部屋詳細照会+入居履歴 |
| `RoomService` | `create(dto)` | 部屋新規登録 |
| `RoomService` | `update(roomId, dto)` | 部屋編集 |
| `RoomService` | `delete(roomId)` | 論理削除（関連チェック） |
| `RoomService` | `getCurrentStatus(roomId)` | 部屋状態リアルタイム計算 |

### 3.3 Repository

| インタフェース | メソッド | 説明 |
|------|------|------|
| `RoomRepository` | `findByDormitoryId(dormitoryId)` | 寮IDで検索 |
| `RoomRepository` | `findByDormitoryIdAndName(dormitoryId, name)` | 名称重複チェック |

### 3.4 部屋状態判定ロジック

```java
public RoomStatus getCurrentStatus(String roomId) {
    LocalDate today = LocalDate.now();
    Optional<OccupancyHistory> current = occupancyHistoryRepository
        .findCurrentOccupancy(roomId, today);
    if (current.isPresent()) return RoomStatus.OCCUPIED;
    Optional<OccupancyHistory> future = occupancyHistoryRepository
        .findFutureOccupancy(roomId, today);
    if (future.isPresent()) return RoomStatus.RESERVED;
    return RoomStatus.VACANT;
}
```

---

## 4. データベース

> 詳細は `Data_Model_Design.md` 第2節 部屋（Room）テーブルを参照。

---

## 5. フロントエンド設計

### 5.1 ページコンポーネント

- `RoomListPanel.vue` — 寮詳細ページ内埋め込み部屋リスト
- `RoomDetailPage.vue` — 部屋詳細ページ
- `RoomFormDialog.vue` — 部屋新規登録/編集ダイアログ

### 5.2 RoomListPanel 主要インタラクション

| シナリオ | 動作 |
|------|------|
| 空室部屋 | 緑色ステータスラベル「空室」 |
| 入居中部屋 | 橙色ステータスラベル「入居中」、入居者名表示 |
| 部屋行クリック | `/rooms/{roomId}` 詳細ページへ遷移 |

### 5.3 RoomDetailPage エリア構造

- **エリア1**：部屋基本情報カード（名称/面積/定員/所属寮/状態）
- **エリア2**：現在の入居者情報（存在する場合）
- **エリア3**：入居履歴テーブル（過去の入居記録）
- **エリア4**：操作ボタン（入居登録/退寮登録/部屋編集/備品管理）
