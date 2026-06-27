# 寮費管理モジュール 詳細設計書

> 対応要件：Stage3_PRD 寮費管理 | ページルート：`/fees` | 技術スタック：Vue3 + Spring Boot + MySQL

---

## 1. モジュール概要

本モジュールは寮費の自動算定と管理を担当する。寮費計算式：**部屋面積（㎡）× 単価（円/㎡/日）× 入居日数**。草稿→確定の状態遷移をサポートし、算出根拠を保存してトレーサビリティを確保する。

### 1.1 コア機能

| 機能 | 説明 |
|------|------|
| 寮費自動算定 | 対象年月 + 部屋面積 × 日割 で自動計算 |
| 寮費一覧 | 対象年月/社員/確定状態で絞り込み |
| 寮費確定 | 草稿 → 確定、確定後は編集不可 |
| 算出根拠表示 | 面積、日数、単価の明細を表示 |
| 寮費履歴照会 | 社員の過去寮費記録を閲覧 |
| 将来拡張 | 社員区分別単価ルール（予約インタフェース） |

### 1.2 計算式

```
算出金額 = area_sqm × unit_price × stay_days

例:
  部屋面積: 14.5 ㎡
  単価: 200 円/㎡/日
  入居日数: 30 日
  算出金額 = 14.5 × 200 × 30 = 87,000 円
```

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/fees` | 寮費一覧（ページング+絞り込み） | ADMIN/FINANCE |
| GET | `/api/fees/{id}` | 寮費詳細 | ADMIN/FINANCE |
| POST | `/api/fees/generate` | 対象年月の寮費生成 | ADMIN/FINANCE |
| PUT | `/api/fees/{id}/confirm` | 確定 | FINANCE |
| PUT | `/api/fees/{id}/unconfirm` | 確定取消 | FINANCE |
| GET | `/api/fees/employee/{employeeId}` | 社員寮費履歴 | ADMIN/FINANCE |
| GET | `/api/fees/export` | 寮費データエクスポート | FINANCE |

### 2.2 インタフェース詳細設計

#### POST /api/fees/generate

**Request:**
```json
{
  "targetYearMonth": "string (必須, YYYYMM, 例: 202606)",
  "employeeIds": ["string"] (任意, 空の場合は全員生成)
}
```

**Response (200):**
```json
{
  "code": 0, "message": "寮費を生成しました",
  "data": {
    "targetYearMonth": "202606", "totalGenerated": 35, "totalAmount": 3045000,
    "details": [{
      "feeId": "F202606001", "employeeId": "E001", "employeeName": "山田太郎",
      "areaSqm": 14.5, "stayDays": 30, "unitPrice": 200, "calculatedAmount": 87000
    }]
  }
}
```

#### GET /api/fees

**Query Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| page | int | | ページ番号 |
| size | int | | 1ページあたり件数 |
| targetYm | string | | 対象年月 YYYYMM |
| employeeId | string | | 社員ID |
| status | string | | `DRAFT` / `CONFIRMED` |

#### PUT /api/fees/{id}/confirm

**Response (200):**
```json
{
  "code": 0, "message": "寮費を確定しました",
  "data": { "feeId": "F202606001", "status": "CONFIRMED", "confirmedAt": "2026-06-15T10:30:00" }
}
```

---

## 3. コアロジック

### 3.1 入居日数計算

```java
public int calculateStayDays(String employeeId, String targetYm) {
    YearMonth ym = YearMonth.parse(targetYm, DateTimeFormatter.ofPattern("yyyyMM"));
    LocalDate monthStart = ym.atDay(1), monthEnd = ym.atEndOfMonth();
    List<OccupancyHistory> histories = occupancyRepository
        .findByEmployeeAndMonth(employeeId, monthStart, monthEnd);
    int totalDays = 0;
    for (OccupancyHistory h : histories) {
        LocalDate effectiveStart = h.getMoveInDate().isAfter(monthStart) 
            ? h.getMoveInDate() : monthStart;
        LocalDate effectiveEnd = h.getMoveOutDate() != null 
            && h.getMoveOutDate().isBefore(monthEnd)
            ? h.getMoveOutDate() : monthEnd;
        totalDays += ChronoUnit.DAYS.between(effectiveStart, effectiveEnd) + 1;
    }
    return totalDays;
}
```

### 3.2 単価取得（将来拡張対応）

```java
public BigDecimal getUnitPrice(String employeeId) {
    return defaultUnitPrice; // 現在は固定単価（例: 200 円/㎡/日）
    // 将来: employeeType に応じた単価テーブルから取得
}
```

---

## 4. クラス設計

### 4.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `FeeController` | `/api/fees` | 寮費管理 REST API |

### 4.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `FeeService` | `list(page, size, filters)` | ページング検索 |
| `FeeService` | `getById(id)` | 詳細照会 |
| `FeeService` | `generate(targetYm, employeeIds)` | 寮費生成 |
| `FeeService` | `confirm(id)` | 確定 |
| `FeeService` | `unconfirm(id)` | 確定取消 |
| `FeeService` | `calculateStayDays(empId, targetYm)` | 入居日数計算 |
| `FeeService` | `getUnitPrice(empId)` | 単価取得（将来拡張） |
| `FeeService` | `getEmployeeFeeHistory(empId)` | 社員寮費履歴 |

### 4.3 Repository

| インタフェース | メソッド | 説明 |
|------|------|------|
| `FeeRepository` | `findByTargetYm(targetYm)` | 対象年月検索 |
| `FeeRepository` | `findByEmployee(employeeId)` | 社員寮費検索 |
| `FeeRepository` | `existsByTargetYm(targetYm)` | 重複生成防止 |

---

## 5. データベース

> 詳細は `Data_Model_Design.md` 第6節 寮費（Fee）テーブルを参照。

---

## 6. フロントエンド設計

### 6.1 ページコンポーネント

- `FeeListPage.vue` — 寮費管理メインページ
- `FeeGenerateDialog.vue` — 寮費生成確認ダイアログ
- `FeeDetailDrawer.vue` — 寮費詳細ドロワー

### 6.2 FeeListPage 主要インタラクション

| シナリオ | 動作 |
|------|------|
| 対象年月選択 | 年月ドロップダウン（YYYYMM） |
| 生成ボタン | 対象年月選択 → 確認 → 生成 |
| 既存対象月 | 「再生成」ボタン利用可、先に確定取消が必要 |
| 確定操作 | 単行「確定」ボタン / 一括確定 |
| 草稿状態 | 青色ラベル「草稿」 |
| 確定状態 | 緑色ラベル「確定」、操作ボタンがグレーアウト |
