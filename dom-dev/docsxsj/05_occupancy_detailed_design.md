# 入退寮管理モジュール 詳細設計書

> 対応要件：BR-03, BR-04, BR-05 | ページルート：`/occupancy` | 技術スタック：Vue3 + Spring Boot + MySQL

---

## 1. モジュール概要

本モジュールはシステムの中核業務フローモジュールであり、社員の入居登録と退寮処理を管理する。入居登録時に多重業務チェック（性別一致、期間重複、初回利用日記録）を実行する、業務ルールが最も密集したモジュールである。

### 1.1 コア機能

| 機能 | 説明 | 関連BR |
|------|------|------|
| 入居登録 | 社員入寮情報の記録 | BR-03/04/05/06 |
| 退寮登録 | 退寮日と理由の記録 | BR-09 |
| 期間重複チェック | 同一部屋同一期間複数人禁止 | BR-03 |
| 社員重複チェック | 同一社員入居期間重複禁止 | BR-04 |
| 性別一致チェック | 入居者性別 vs 寮種別 | BR-05 |
| 初回利用日記録 | 日本社員初回入居時自動設定 | BR-06 |
| 入退寮履歴照会 | 条件別履歴検索 | — |

### 1.2 業務ルール

| ルール | トリガー | 検証ロジック |
|------|------|------|
| BR-03 | 入居登録 | 同一部屋の既存入居記録と期間重複がないこと |
| BR-04 | 入居登録 | 同一社員の他入居記録と期間重複がないこと |
| BR-05 | 入居登録 | 社員.gender == 寮.dormitory_type |
| BR-06 | 入居登録 | 日本社員 && 初回入居 → first_use_date = move_in_date |

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/occupancy` | 入退寮履歴一覧（ページング+絞り込み） | ADMIN/MANAGER |
| GET | `/api/occupancy/{id}` | 入居記録詳細 | ADMIN/MANAGER |
| POST | `/api/occupancy/move-in` | 入居登録 | ADMIN/MANAGER |
| POST | `/api/occupancy/{id}/move-out` | 退寮登録 | ADMIN/MANAGER |
| GET | `/api/occupancy/check-conflict` | 期間重複事前チェック | ADMIN/MANAGER |

### 2.2 インタフェース詳細設計

#### POST /api/occupancy/move-in

**Request:**
```json
{
  "employeeId": "string (必須)",
  "dormitoryId": "string (必須)",
  "roomId": "string (必須)",
  "moveInDate": "date (必須, YYYY-MM-DD)",
  "expectedMoveOutDate": "date (任意, YYYY-MM-DD)"
}
```

**処理フロー:**
```
1. パラメータバリデーション
2. 社員情報検索 → gender, employeeType 取得
3. 寮情報検索 → dormitoryType 取得
4. BR-05 チェック: employee.gender == dormitory.dormitoryType
5. BR-03 チェック: roomId 配下の期間重複記録検索
6. BR-04 チェック: employeeId の期間重複記録検索
7. 全チェック通過 → OccupancyHistory 作成
8. BR-06: JapanEmployee && 初回入居 → first_use_date 設定
9. 保存 → occupancyId 返却
```

**Response (201):**
```json
{
  "code": 0, "message": "入居を登録しました",
  "data": {
    "occupancyId": "O202606001", "employeeId": "E001", "employeeName": "山田太郎",
    "dormitoryName": "東京第一寮", "roomName": "洋室",
    "moveInDate": "2026-06-01", "firstUseDate": "2026-06-01", "isFirstUse": true
  }
}
```

**Response (409) — BR-05 性別不一致:**
```json
{
  "code": 409, "ruleCode": "BR-05",
  "message": "入居者の性別が寮種別と一致しません。この寮は男性寮です",
  "data": { "employeeGender": "FEMALE", "dormitoryType": "MALE" }
}
```

**Response (409) — BR-03 部屋重複:**
```json
{
  "code": 409, "ruleCode": "BR-03",
  "message": "この部屋は指定期間内に既に入居者がいます",
  "data": { "conflictingOccupancy": { "occupancyId": "O202604001", "employeeName": "鈴木一郎", "moveInDate": "2026-04-01", "moveOutDate": null } }
}
```

#### POST /api/occupancy/{id}/move-out

**Request:**
```json
{
  "moveOutDate": "date (必須, YYYY-MM-DD, >= moveInDate)",
  "moveOutReason": "string (任意, 0-255文字)"
}
```

---

## 3. 業務フロー

### 3.1 入居登録フロー

```text
POST /api/occupancy/move-in
  ↓
OccupancyService.moveIn(dto)
  ├── 1. validateParams(dto)
  ├── 2. Employee employee = employeeService.getById(dto.employeeId)
  ├── 3. Dormitory dorm = dormitoryService.getById(dto.dormitoryId)
  ├── 4. Room room = roomService.getById(dto.roomId)
  ├── 5. checkGenderMatch(employee.gender, dorm.dormitoryType)  ─── BR-05
  │      └── 不一致 → throw BR05Exception
  ├── 6. checkRoomConflict(room.roomId, dto.moveInDate, ...) ─── BR-03
  │      └── 重複 → throw BR03Exception(conflict)
  ├── 7. checkEmployeeConflict(employee.employeeId, ...) ─── BR-04
  │      └── 重複 → throw BR04Exception(conflict)
  ├── 8. OccupancyHistory entity = buildEntity(dto, employee, dorm, room)
  ├── 9. if isJapanEmployee(employee) && isFirstOccupancy(employee):
  │        entity.firstUseDate = dto.moveInDate    ─── BR-06
  ├── 10. occupancyRepository.save(entity)
  └── 11. return response(entity)
```

### 3.2 期間重複判定ロジック

```java
public boolean hasRoomConflict(String roomId, LocalDate newMoveIn, LocalDate newMoveOut) {
    LocalDate endDate = newMoveOut != null ? newMoveOut : LocalDate.of(2099,12,31);
    List<OccupancyHistory> conflicts = repository.findByRoomAndPeriod(roomId, newMoveIn, endDate);
    // SQL: SELECT * FROM occupancy_history
    // WHERE room_id = ? AND is_deleted = FALSE
    //   AND move_in_date < :endDate
    //   AND (move_out_date IS NULL OR move_out_date > :startDate)
    return !conflicts.isEmpty();
}
```

---

## 4. クラス設計

### 4.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `OccupancyController` | `/api/occupancy` | 入退寮管理 REST API |

### 4.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `OccupancyService` | `list(page, size, filters)` | ページング検索 |
| `OccupancyService` | `getById(id)` | 詳細照会 |
| `OccupancyService` | `moveIn(dto)` | 入居登録（全校験含む） |
| `OccupancyService` | `moveOut(id, dto)` | 退寮登録 |
| `OccupancyService` | `checkGenderMatch(gender, dormType)` | BR-05 チェック |
| `OccupancyService` | `checkRoomConflict(roomId, start, end)` | BR-03 チェック |
| `OccupancyService` | `checkEmployeeConflict(empId, start, end)` | BR-04 チェック |
| `OccupancyService` | `recordFirstUseDate(employee)` | BR-06 記録 |

### 4.3 Repository

| インタフェース | メソッド | 説明 |
|------|------|------|
| `OccupancyHistoryRepository` | `findByRoomAndPeriod(roomId, start, end)` | BR-03 重複検索 |
| `OccupancyHistoryRepository` | `findByEmployeeAndPeriod(empId, start, end)` | BR-04 重複検索 |
| `OccupancyHistoryRepository` | `findCurrentByRoom(roomId, today)` | 現在入居検索 |
| `OccupancyHistoryRepository` | `countByEmployee(employeeId)` | 社員入居回数 |

### 4.4 例外クラス

| クラス名 | 説明 |
|------|------|
| `GenderMismatchException` | BR-05 性別不一致例外 |
| `RoomConflictException` | BR-03 部屋重複例外 |
| `EmployeeConflictException` | BR-04 社員重複例外 |

---

## 5. データベース

> 詳細は `Data_Model_Design.md` 第4節 入居履歴（OccupancyHistory）テーブルを参照。

---

## 6. フロントエンド設計

### 6.1 ページコンポーネント

- `OccupancyListPage.vue` — 入退寮管理メインページ
- `MoveInDialog.vue` — 入居登録ダイアログ
- `MoveOutDialog.vue` — 退寮登録ダイアログ

### 6.2 MoveInDialog 主要インタラクション

| ステップ | 操作 | 検証 |
|------|------|------|
| 1 | 社員選択/検索 | 性別/区分を自動表示 |
| 2 | 寮選択 | 性別で選択可能寮をフィルタ（BR-05事前） |
| 3 | 部屋選択 | 現在空室のみ表示 |
| 4 | 入寮日選択 | 日付ピッカー |
| 5 | 送信 | フロントエンドで先に `check-conflict` API を呼出 |

### 6.3 MoveInDialog フォーム連動

- 社員選択（男性）→ 寮ドロップダウンに「男性寮」のみ表示
- 寮選択 → 部屋ドロップダウンに該当寮の空室のみ表示
- 入寮日選択 → 予想退寮日をリアルタイムプレビュー（任意）
