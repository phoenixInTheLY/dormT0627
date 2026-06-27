# 操作ログモジュール 詳細設計書

> 対応要件：Stage3_PRD 操作ログ（非機能要件） | ページルート：`/audit` | 技術スタック：Vue3 + Spring Boot + MySQL

---

## 1. モジュール概要

本モジュールはシステム内のキー操作の監査ログを記録・表示する。記録対象は入退寮操作、寮費決定操作、備品処理操作の3種類。AOP アスペクトによる自動インターセプト記録方式を採用し、業務コードへの侵入を回避する。

### 1.1 コア機能

| 機能 | 説明 |
|------|------|
| 自動記録 | @Auditable アノテーション + AOP アスペクトで自動記録 |
| 操作種別 | 入退寮 / 寮費決定 / 備品処理 |
| 変更前後データ | JSON 形式で変更前後の差分を保存 |
| ログ照会 | 操作種別/日付/ユーザーで絞り込み |
| データ保持 | 5年以上の履歴保持 |

### 1.2 記録対象操作

| 操作種別 | 列挙値 | トリガー操作 |
|------|------|------|
| 入退寮 | OCCUPANCY | 入居登録、退寮登録 |
| 寮費決定 | FEE | 寮費確定、確定取消 |
| 備品処理 | EQUIPMENT | 備品処理登録、更新 |

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| GET | `/api/audit-logs` | 操作ログ一覧（ページング+絞り込み） | ADMIN |
| GET | `/api/audit-logs/{id}` | ログ詳細 | ADMIN |
| GET | `/api/audit-logs/export` | ログエクスポート | ADMIN |

### 2.2 インタフェース詳細設計

#### GET /api/audit-logs

**Query Parameters:**
| パラメータ | 型 | 必須 | 説明 |
|------|------|------|------|
| page | int | | ページ番号、デフォルト1 |
| size | int | | 1ページあたり件数、デフォルト20 |
| operationType | string | | `OCCUPANCY` / `FEE` / `EQUIPMENT` |
| startDate | date | | 開始日 |
| endDate | date | | 終了日 |
| operator | string | | 操作者検索 |
| keyword | string | | 対象ID/説明検索 |

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "total": 250,
    "items": [{
      "logId": 12345, "operationType": "OCCUPANCY", "operationTypeLabel": "入退寮",
      "targetId": "O202606001", "targetDesc": "山田太郎 入居 - 東京第一寮 洋室",
      "action": "MOVE_IN", "operator": "admin",
      "beforeData": null,
      "afterData": { "employeeId": "E001", "roomId": "R001", "moveInDate": "2026-06-01" },
      "createdAt": "2026-06-01T09:15:00"
    }, {
      "logId": 12346, "operationType": "FEE", "operationTypeLabel": "寮費決定",
      "targetId": "F202605001", "targetDesc": "山田太郎 2026年5月 寮費確定",
      "action": "CONFIRM", "operator": "finance_user",
      "beforeData": { "status": "DRAFT" }, "afterData": { "status": "CONFIRMED" },
      "createdAt": "2026-06-01T10:30:00"
    }]
  }
}
```

#### GET /api/audit-logs/{id}

**Response (200):**
```json
{
  "code": 0,
  "data": {
    "logId": 12345, "operationType": "OCCUPANCY",
    "targetId": "O202606001", "targetDesc": "山田太郎 入居 - 東京第一寮 洋室",
    "action": "MOVE_IN", "operator": "admin", "ipAddress": "192.168.1.100",
    "beforeData": null,
    "afterData": {
      "employeeId": "E001", "employeeName": "山田太郎",
      "dormitoryId": "D001", "dormitoryName": "東京第一寮",
      "roomId": "R001", "roomName": "洋室", "moveInDate": "2026-06-01"
    },
    "requestId": "req-abc123", "createdAt": "2026-06-01T09:15:00"
  }
}
```

---

## 3. コアロジック

### 3.1 AOP アスペクト実装

```java
@Aspect
@Component
public class AuditLogAspect {
    
    @Around("@annotation(auditable)")
    public Object audit(ProceedingJoinPoint joinPoint, Auditable auditable) {
        Object[] args = joinPoint.getArgs();
        String operator = SecurityContextHolder.getCurrentUser();
        String targetId = extractTargetId(args);
        String beforeData = auditable.logBefore() 
            ? getBeforeData(auditable.entityClass(), targetId) : null;
        
        Object result;
        try {
            result = joinPoint.proceed();
            String afterData = getAfterData(auditable.entityClass(), targetId);
            auditLogService.record(
                auditable.operationType(), targetId, auditable.action(),
                operator, beforeData, afterData
            );
        } catch (Exception e) {
            auditLogService.recordFailure(
                auditable.operationType(), targetId, operator, e.getMessage()
            );
            throw e;
        }
        return result;
    }
}
```

### 3.2 @Auditable アノテーション

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    OperationType operationType();  // OCCUPANCY / FEE / EQUIPMENT
    String action();                // MOVE_IN / MOVE_OUT / CONFIRM / ...
    Class<?> entityClass();         // エンティティクラス
    boolean logBefore() default true;
}
```

### 3.3 使用例

```java
@Auditable(operationType = OperationType.OCCUPANCY, action = "MOVE_IN", entityClass = OccupancyHistory.class)
public OccupancyHistory moveIn(MoveInDTO dto) { /* 業務ロジック... */ }
```

---

## 4. クラス設計

### 4.1 Controller

| クラス名 | パス | 説明 |
|------|------|------|
| `AuditLogController` | `/api/audit-logs` | 操作ログ REST API |

### 4.2 Service

| クラス名 | メソッド | 説明 |
|------|------|------|
| `AuditLogService` | `list(page, size, filters)` | ページング検索 |
| `AuditLogService` | `getById(logId)` | 詳細照会 |
| `AuditLogService` | `record(type, targetId, action, operator, before, after)` | ログ記録 |
| `AuditLogService` | `recordFailure(type, targetId, operator, error)` | 失敗記録 |
| `AuditLogService` | `export(filters)` | ログエクスポート |

### 4.3 Aspect

| クラス名 | 説明 |
|------|------|
| `AuditLogAspect` | AOP アスペクト、@Auditable アノテーションメソッドをインターセプト |

### 4.4 Repository

| インタフェース | メソッド | 説明 |
|------|------|------|
| `AuditLogRepository` | `findByTypeAndDate(type, start, end, pageable)` | 種別+日付検索 |
| `AuditLogRepository` | `findByOperator(operator, pageable)` | 操作者検索 |

---

## 5. データベース

> 詳細は `Data_Model_Design.md` 第9節 操作ログ（AuditLog）テーブルを参照。

### 5.1 主要インデックス

| インデックス | フィールド | 説明 |
|------|------|------|
| PK | log_id | 主キー（BIGINT 自動採番） |
| IDX_TYPE_TIME | operation_type, created_at | 種別+時間検索 |
| IDX_OPERATOR | operator, created_at | 操作者検索 |
| IDX_TARGET | target_id | 対象ID検索 |

### 5.2 データアーカイブ戦略

- オンライン保持：2年（`created_at >= DATE_SUB(NOW(), INTERVAL 2 YEAR)`）
- アーカイブ：2年超のデータをアーカイブテーブル `audit_log_archive` に自動移行
- アーカイブジョブ：毎月1日未明に実行

---

## 6. フロントエンド設計

### 6.1 ページコンポーネント

- `AuditLogPage.vue` — 操作ログページ

### 6.2 AuditLogPage 主要インタラクション

| シナリオ | 動作 |
|------|------|
| 絞り込みエリア | 操作種別ドロップダウン / 日付区間ピッカー / 操作者検索 |
| ログテーブル | 列：ID, 種別(カラーラベル), 対象, 操作, 操作者, 日時, 詳細 |
| 種別カラーラベル | OCCUPANCY=青, FEE=緑, EQUIPMENT=橙 |
| 行クリック | 詳細パネル展開、JSON Diff（変更前後比較）表示 |
| エクスポート | 「CSVエクスポート」ボタン |
| ページング | 大ページング（1ページ20件、ログ量が多いため） |

### 6.3 JSON Diff 表示

```text
変更前:                        変更後:
{                              {
  "status": "DRAFT"              "status": "CONFIRMED"
}                              }
          ──── status: DRAFT → CONFIRMED ────
```
