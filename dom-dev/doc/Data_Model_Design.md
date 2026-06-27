# 数据模型设计（实体定义）

> 基于《【暫定版】寮管理システム 要件定義書_A.docx》提取的实体与字段定义。

---

## 实体关系概览

```
寮 (Dormitory) 1──N 部屋 (Room)
寮 (Dormitory) 1──N 入居履歴 (OccupancyHistory)
部屋 (Room) 1──N 入居履歴 (OccupancyHistory)
社員 (Employee) 1──N 入居履歴 (OccupancyHistory)
社員 (Employee) 1──1 初回利用日 (FirstUseDate) [日本社員のみ]
入居履歴 (OccupancyHistory) 1──N 寮費 (Fee)
入居履歴 (OccupancyHistory) 1──N 備品処理 (EquipmentProcess)
備品マスタ (EquipmentMaster) 1──N 備品処理 (EquipmentProcess)
```

---

## 1. 寮（Dormitory）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| dormitory_id | VARCHAR | ✅ | 寮ID（主键） |
| dormitory_name | VARCHAR(100) | ✅ | 寮名称 |
| address | VARCHAR(255) | ✅ | 住所（東京・大阪等） |
| layout | VARCHAR(20) | ✅ | 間取り（例：3DK） |
| dormitory_type | ENUM('MALE','FEMALE') | ✅ | 寮種別（男性寮／女性寮）— 登録後変更不可 |
| remarks | TEXT | | 備考 |
| is_deleted | BOOLEAN | ✅ | 論理削除フラグ |
| created_at | DATETIME | ✅ | 作成日時 |
| updated_at | DATETIME | ✅ | 更新日時 |

**业务规则：**
- BR-01：dormitory_type は登録時に必須選択、保存後変更不可
- BR-02：同一戸内での男女混在は禁止（入居時にチェック）

---

## 2. 部屋（Room）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| room_id | VARCHAR | ✅ | 部屋ID（主键） |
| dormitory_id | VARCHAR | ✅ | 寮ID（外键→Dormitory） |
| room_name | VARCHAR(50) | ✅ | 部屋名称（例：洋室／手前洋室） |
| area_sqm | DECIMAL(5,2) | ✅ | 部屋面積（㎡） |
| capacity | INT | ✅ | 定員（原則：1名） |
| is_deleted | BOOLEAN | ✅ | 論理削除フラグ |
| created_at | DATETIME | ✅ | 作成日時 |
| updated_at | DATETIME | ✅ | 更新日時 |

---

## 3. 社員（Employee）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| employee_id | VARCHAR | ✅ | 社員ID（主键） |
| employee_name | VARCHAR(100) | ✅ | 社員氏名 |
| employee_type | ENUM('JP_REGULAR','JP_CONTRACT','CN_BUSINESS') | ✅ | 社員区分（日本正社員/日本契約社員/中国出張社員） |
| gender | ENUM('MALE','FEMALE') | ✅ | 性別 |
| is_deleted | BOOLEAN | ✅ | 論理削除フラグ |
| created_at | DATETIME | ✅ | 作成日時 |
| updated_at | DATETIME | ✅ | 更新日時 |

---

## 4. 入居履歴（OccupancyHistory）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| occupancy_id | VARCHAR | ✅ | 入居履歴ID（主键） |
| employee_id | VARCHAR | ✅ | 社員ID（外键→Employee） |
| dormitory_id | VARCHAR | ✅ | 寮ID（外键→Dormitory） |
| room_id | VARCHAR | ✅ | 部屋ID（外键→Room） |
| move_in_date | DATE | ✅ | 入寮日（開始日） |
| move_out_date | DATE | | 退寮日（終了日） |
| move_out_reason | VARCHAR(255) | | 退寮理由（任意） |
| first_use_date | DATE | | 初めて寮を使用した日（日本社員のみ自動設定） |
| is_deleted | BOOLEAN | ✅ | 論理削除フラグ |
| created_at | DATETIME | ✅ | 作成日時 |
| updated_at | DATETIME | ✅ | 更新日時 |

**业务规则：**
- BR-03：同一部屋 × 同一期間で複数人入居は禁止
- BR-04：入居期間の重複は禁止（同一社員）
- BR-05：入居者の性別と寮種別が一致しない場合入居不可
- BR-06：first_use_date は日本社員（JP_REGULAR/JP_CONTRACT）の初回入居時のみ自動設定
- BR-07：first_use_date は部屋移動・一時退寮でも上書きしない
- BR-09：空き室 = 入居履歴なし or move_out_date 以降で次回入居予定なし

**重複チェックSQLパターン：**
```sql
-- 同一部屋・同一期間の重複チェック
SELECT COUNT(*) FROM occupancy_history
WHERE room_id = ?
  AND is_deleted = FALSE
  AND move_in_date < ?  -- 新規入居の退寮日
  AND (move_out_date IS NULL OR move_out_date > ?)  -- 新規入居の入寮日
```

---

## 5. 初回利用日（FirstUseDate）— 参照用ビュー/管理テーブル

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| employee_id | VARCHAR | ✅ | 社員ID（日本社員のみ） |
| first_use_date | DATE | ✅ | 初めて寮を使用した入寮日 |
| total_use_days | INT | | 通算利用日数（計算項目） |
| warning_flag | BOOLEAN | | 長期利用警告（通算≥3年） |

**业务规则：**
- BR-08：total_use_days ≥ 1095日（約3年）で warning_flag = TRUE

---

## 6. 寮費（Fee）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| fee_id | VARCHAR | ✅ | 寮費ID（主键） |
| employee_id | VARCHAR | ✅ | 社員ID（外键→Employee） |
| occupancy_id | VARCHAR | ✅ | 入居履歴ID（外键→OccupancyHistory） |
| target_ym | VARCHAR(6) | ✅ | 対象年月（YYYYMM） |
| calculated_amount | DECIMAL(10,2) | ✅ | 算出金額 |
| area_sqm | DECIMAL(5,2) | ✅ | 算出根拠：部屋面積 |
| stay_days | INT | ✅ | 算出根拠：入居日数 |
| unit_price | DECIMAL(8,2) | ✅ | 算出根拠：単価（円/㎡/日） |
| status | ENUM('DRAFT','CONFIRMED') | ✅ | 確定ステータス |
| is_deleted | BOOLEAN | ✅ | 論理削除フラグ |
| created_at | DATETIME | ✅ | 作成日時 |
| updated_at | DATETIME | ✅ | 更新日時 |

**計算式：**
```
calculated_amount = area_sqm × unit_price × stay_days
```

**将来拡張：** employee_type 別の unit_price 差別化

---

## 7. 備品マスタ（EquipmentMaster）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| equipment_id | VARCHAR | ✅ | 備品ID（主键） |
| equipment_name | VARCHAR(100) | ✅ | 備品名称（ベッド、机、椅子等） |
| equipment_type | VARCHAR(50) | ✅ | 備品種別 |
| is_deleted | BOOLEAN | ✅ | 論理削除フラグ |
| created_at | DATETIME | ✅ | 作成日時 |
| updated_at | DATETIME | ✅ | 更新日時 |

---

## 8. 備品処理（EquipmentProcess）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| process_id | VARCHAR | ✅ | 処理ID（主键） |
| occupancy_id | VARCHAR | ✅ | 入居履歴ID（外键→OccupancyHistory） |
| equipment_id | VARCHAR | ✅ | 備品ID（外键→EquipmentMaster） |
| process_type | ENUM('DISPOSE','STORE','REUSE') | ✅ | 処理方式（廃棄／保管／次回利用） |
| storage_location | VARCHAR(255) | | 保管場所 |
| status | VARCHAR(20) | ✅ | ステータス |
| processed_at | DATETIME | | 処理日時 |
| is_deleted | BOOLEAN | ✅ | 論理削除フラグ |
| created_at | DATETIME | ✅ | 作成日時 |
| updated_at | DATETIME | ✅ | 更新日時 |

> ⚠️ 入居時備品準備管理は今回開発対象外

---

## 9. 操作日志（AuditLog）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| log_id | BIGINT | ✅ | 日志ID（主键、自動採番） |
| operation_type | ENUM('OCCUPANCY','FEE','EQUIPMENT') | ✅ | 操作类型 |
| target_id | VARCHAR | ✅ | 対象ID |
| target_desc | VARCHAR(255) | | 対象説明 |
| operator | VARCHAR(100) | ✅ | 操作者 |
| before_data | JSON | | 変更前データ |
| after_data | JSON | | 変更後データ |
| created_at | DATETIME | ✅ | 操作日時 |

---

## 共通設計方針

- **論理削除**：全テーブル `is_deleted` フラグを採用、物理削除は行わない
- **履歴保持**：5年以上のデータ保持を前提としたインデックス設計
- **同時利用**：20名程度の同時操作を想定
- **監査証跡**：入退寮・寮費決定・備品処理の3系統を操作ログに記録
