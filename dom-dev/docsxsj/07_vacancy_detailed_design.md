# 空き室管理モジュール 詳細設計書

> 対応要件：BR-09 | ページルート：`/vacancies` | 技術スタック：Vue3 + Spring Boot + MySQL

---

## 1. モジュール概要

本モジュールは各寮の空き室情報をリアルタイムに判定・表示する。空室は「入居履歴が存在しない部屋」または「現在日が退寮日以降で、次の入居予定がない部屋」と定義される。性別条件フィルタにより、入居割当時の男女混在を防止する。

### 1.1 コア機能

| 機能 | 説明 | 関連BR |
|------|------|------|
| 空き室一覧 | 寮単位で空室リストを表示 | BR-09 |
| 空室ステータス | 部屋単位の空き/入居中/予約済表示 | BR-09 |
| 性別フィルタ | 入居希望者の性別で入居可能寮をフィルタ | — |
| 空室統計 | 全体空室数・男性/女性別空室数 | — |

### 1.2 業務ルール

| ルール | 説明 |
|------|------|
| BR-09 | 空き室 = 入居履歴なし OR (退寮日以降 AND 次回入居予定なし) |

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/vacancies` | 空室一覧 | ADMIN/MANAGER |
| GET | `/api/vacancies/dormitory/{dormitoryId}` | 指定寮の空室一覧 | ADMIN/MANAGER |
| GET | `/api/vacancies/stats` | 空室統計 | ADMIN/MANAGER |
| GET | `/api/vacancies/check/{roomId}` | 指定部屋の空室状態チェック | ADMIN/MANAGER |

### 2.2 インタフェース詳細設計

#### GET /api/vacancies

**Query Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| gender | string | | `MALE` / `FEMALE` — 入居希望者の性別でフィルタ |
| area | string | | 地区絞り込み：`TOKYO` / `OSAKA` |
| dormitoryType | string | | 寮種別（genderと連動時は省略可） |

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "totalVacancies": 12, "maleVacancies": 5, "femaleVacancies": 7,
    "dormitories": [{
      "dormitoryId": "D001", "dormitoryName": "東京第一寮",
      "dormitoryType": "MALE", "totalRooms": 3, "vacantRooms": 1,
      "rooms": [{
        "roomId": "R001", "roomName": "洋室", "areaSqm": 14.5,
        "status": "OCCUPIED", "currentOccupant": "山田太郎", "moveInDate": "2026-04-01"
      }, {
        "roomId": "R002", "roomName": "手前洋室", "areaSqm": 12.0,
        "status": "VACANT"
      }]
    }]
  }
}
```

#### GET /api/vacancies/stats

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "totalRooms": 45, "occupiedRooms": 33, "vacantRooms": 12, "occupancyRate": "73.3%",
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

---

## 3. コアロジック

### 3.1 空室判定アルゴリズム（BR-09）

```java
public boolean isRoomVacant(String roomId, LocalDate targetDate) {
    List<OccupancyHistory> histories = occupancyRepository.findByRoomId(roomId);
    if (histories.isEmpty()) return true; // Step 1: 入居履歴なし → 空室
    
    // Step 2: 指定日の有効な入居記録を確認
    List<OccupancyHistory> activeOnDate = histories.stream()
        .filter(h -> !h.getMoveInDate().isAfter(targetDate))
        .filter(h -> h.getMoveOutDate() == null || !h.getMoveOutDate().isBefore(targetDate))
        .collect(Collectors.toList());
    if (!activeOnDate.isEmpty()) return false; // 入居中
    
    // Step 3: 将来の入居予定を確認
    List<OccupancyHistory> futureReservations = histories.stream()
        .filter(h -> h.getMoveInDate().isAfter(targetDate))
        .collect(Collectors.toList());
    if (!futureReservations.isEmpty()) return false; // 予約済
    
    return true; // Step 4: 退寮日以降で次回予定なし → 空室
}
```

### 3.2 性別条件フィルタ

```java
public List<DormitoryVacancyDTO> getVacanciesByGender(String gender) {
    String dormitoryType = gender; // 1:1 マッピング
    List<Dormitory> dorms = dormitoryRepository.findByType(dormitoryType);
    return dorms.stream().map(this::buildDormitoryVacancyDTO).collect(Collectors.toList());
}
```

---

## 4. クラス設計

### 4.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `VacancyController` | `/api/vacancies` | 空室管理 REST API |

### 4.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `VacancyService` | `getVacancies(gender, area)` | 空室一覧（性別/地区フィルタ） |
| `VacancyService` | `getVacanciesByDormitory(dormitoryId)` | 指定寮の空室 |
| `VacancyService` | `getStats()` | 空室統計 |
| `VacancyService` | `isRoomVacant(roomId, date)` | BR-09 空室判定 |
| `VacancyService` | `checkRoom(roomId)` | 部屋空室状態チェック |

### 4.3 Repository

| インタフェース | メソッド | 説明 |
|------|------|------|
| `OccupancyHistoryRepository` | `findByRoomId(roomId)` | 部屋の全入居履歴 |
| `OccupancyHistoryRepository` | `findActiveOnDate(roomId, date)` | 指定日の入居記録 |
| `OccupancyHistoryRepository` | `findFutureByRoom(roomId, date)` | 将来の入居予定 |

---

## 5. フロントエンド設計

### 5.1 ページコンポーネント

- `VacancyListPage.vue` — 空室一覧ページ
- `VacancyStatsCard.vue` — 空室統計カード（ダッシュボード内埋め込み）

### 5.2 VacancyListPage 主要インタラクション

| シナリオ | 動作 |
|------|------|
| 性別絞り込み | 上部タブ切替：「男性向け」「女性向け」 |
| 寮カード | 各寮1枚のカード、空室数/全室数を表示 |
| 空室バッジ | 緑色バッジ「空室」 |
| 入居中バッジ | 橙色バッジ「入居中」+ 入居者名 |
| 空室クリック | 入居登録ダイアログに遷移（寮+部屋を事前入力） |

### 5.3 VacancyStatsCard（ダッシュボード）

- 総空室数（大数字 + アイコン）
- 男性寮空室数 / 女性寮空室数
- 入居率ドーナツグラフ
- クリックで空室一覧ページへ遷移
