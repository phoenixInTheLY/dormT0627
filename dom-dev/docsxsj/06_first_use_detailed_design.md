# 初回利用日管理モジュール 詳細設計書

> 対応要件：BR-06, BR-07, BR-08 | ページルート：`/first-use` | 技術スタック：Vue3 + Spring Boot + MySQL

---

## 1. モジュール概要

本モジュールは日本社員の「初めて寮を使用した入寮日」（初回利用日）を管理する。この日付は社員の寮利用通算期間の計算に使用され、長期利用警告（≥3年）と寮費値上げ判断のトリガーとなる。中国出張社員は本管理対象外。

### 1.1 コア機能

| 機能 | 説明 | 関連BR |
|------|------|------|
| 初回利用日記録 | 日本社員初回入居時自動設定 | BR-06 |
| 初回利用日保持 | 部屋移動・一時退寮後も上書き禁止 | BR-07 |
| 長期利用警告 | 通算期間 ≥ 3年 で警告フラグ | BR-08 |
| 一覧照会 | 条件別社員初回利用日検索 | — |
| 長期利用者エクスポート | 長期利用者リストの識別・エクスポート | — |

### 1.2 業務ルール

| ルール | 説明 |
|------|------|
| BR-06 | 初回利用日は日本社員（JP_REGULAR / JP_CONTRACT）のみ対象、中国出張社員は対象外 |
| BR-07 | 初回利用日は部屋移動・一時退寮があっても上書きしない |
| BR-08 | 寮利用通算期間 ≥ 3年（1095日）で退寮警告フラグ表示 |

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/first-use` | 初回利用日一覧 | ADMIN/MANAGER/HR |
| GET | `/api/first-use/{employeeId}` | 社員初回利用日詳細 | ADMIN/MANAGER/HR |
| GET | `/api/first-use/long-term` | 長期利用者一覧 | ADMIN/MANAGER/FINANCE |
| GET | `/api/first-use/export` | 長期利用者エクスポート(Excel) | FINANCE |

### 2.2 インタフェース詳細設計

#### GET /api/first-use

**Query Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| page | int | | ページ番号 |
| size | int | | 1ページあたり件数 |
| warningFlag | boolean | | 警告対象絞り込み：true/false |
| keyword | string | | 社員ID/氏名検索 |

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "total": 80,
    "items": [{
      "employeeId": "E001", "employeeName": "山田太郎",
      "employeeType": "JP_REGULAR", "employeeTypeLabel": "日本正社員",
      "firstUseDate": "2023-04-01", "totalUseDays": 1162,
      "warningFlag": true, "currentStatus": "入居中",
      "currentDormitory": "東京第一寮", "currentRoom": "洋室"
    }]
  }
}
```

#### GET /api/first-use/long-term

**Query Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| minDays | int | | 最小利用日数、デフォルト1095（3年） |

---

## 3. コアロジック

### 3.1 初回利用日設定（BR-06）

```java
public void recordFirstUseDateIfNeeded(String employeeId, LocalDate moveInDate) {
    Employee employee = employeeService.getById(employeeId);
    if (!isJapanEmployee(employee.getEmployeeType())) return; // BR-06: 中国出張社員除外
    if (employeeRepository.hasFirstUseDate(employeeId)) return; // BR-07: 上書き禁止
    employeeRepository.updateFirstUseDate(employeeId, moveInDate);
}
```

### 3.2 通算利用日数計算

```java
public long calculateTotalUseDays(String employeeId) {
    LocalDate firstUseDate = getFirstUseDate(employeeId);
    if (firstUseDate == null) return 0;
    LocalDate endDate = getLastOccupancyEndDate(employeeId);
    return ChronoUnit.DAYS.between(firstUseDate, endDate) + 1;
}
```

### 3.3 長期利用警告判定（BR-08）

```java
public boolean isLongTermUser(String employeeId) {
    return calculateTotalUseDays(employeeId) >= 1095; // 3年 = 365 * 3
}
```

---

## 4. クラス設計

### 4.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `FirstUseController` | `/api/first-use` | 初回利用日管理 REST API |

### 4.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `FirstUseService` | `list(page, size, filters)` | 一覧照会 |
| `FirstUseService` | `getByEmployee(employeeId)` | 社員初回利用日詳細 |
| `FirstUseService` | `listLongTermUsers(minDays, page, size)` | 長期利用者一覧 |
| `FirstUseService` | `calculateTotalUseDays(employeeId)` | 通算利用日数 |
| `FirstUseService` | `isLongTermUser(employeeId)` | BR-08 判定 |
| `FirstUseService` | `exportLongTermUsers()` | Excel エクスポート |

### 4.3 Repository

| インタフェース | メソッド | 説明 |
|------|------|------|
| `OccupancyHistoryRepository` | `findFirstByEmployee(employeeId)` | 初回入居記録 |
| `OccupancyHistoryRepository` | `findLastByEmployee(employeeId)` | 最終入居記録 |

---

## 5. データベース

> 初回利用日データは `OccupancyHistory` テーブルの `first_use_date` フィールドに格納。
> 詳細は `Data_Model_Design.md` 第4、第5節を参照。

### 5.1 主要 SQL

```sql
-- 初回利用日設定（BR-06/07）
UPDATE occupancy_history SET first_use_date = :moveInDate
WHERE employee_id = :employeeId AND first_use_date IS NULL;

-- 通算利用日数計算用（BR-08）
SELECT MIN(move_in_date) as first_use_date,
       COALESCE(MAX(move_out_date), CURRENT_DATE) as last_date
FROM occupancy_history
WHERE employee_id = :employeeId AND is_deleted = FALSE;
```

---

## 6. フロントエンド設計

### 6.1 ページコンポーネント

- `FirstUseListPage.vue` — 初回利用日一覧ページ
- `LongTermUsersPanel.vue` — 長期利用者一覧パネル

### 6.2 FirstUseListPage 主要インタラクション

| シナリオ | 動作 |
|------|------|
| 警告アイコン | `warningFlag=true` → 行に ⚠️ アイコン＋赤色行背景 |
| 絞り込み | 「警告対象のみ」チェックボックス |
| エクスポート | 「長期利用者エクスポート」ボタン → Excel ダウンロード |
| 社員行クリック | 詳細展開：初回利用日、通算日数、入退寮履歴リスト |
