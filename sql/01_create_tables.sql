-- ============================================================
-- 寮管理システム 建表 SQL
-- 生成日：2026-06-06
-- 基于：詳細設計書 01〜11 + Data_Model_Design.md
-- 数据库：MySQL 8.0+
-- ============================================================

-- -----------------------------------------------------------
-- 1. sys_user（系统用户表）
-- 来源：01_auth_detailed_design.md §4.1
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `user_id`        VARCHAR(32)   NOT NULL COMMENT 'ユーザーID、PK',
    `username`       VARCHAR(50)   NOT NULL COMMENT 'ユーザー名、UNIQUE',
    `password_hash`  VARCHAR(255)  NOT NULL COMMENT 'BCrypt パスワードハッシュ',
    `display_name`   VARCHAR(100)  NOT NULL COMMENT '表示名',
    `role`           ENUM('ADMIN','MANAGER','HR','FINANCE','STAFF') NOT NULL COMMENT 'ロール',
    `status`         ENUM('ACTIVE','DISABLED') NOT NULL DEFAULT 'ACTIVE' COMMENT '状態',
    `last_login_at`  DATETIME      NULL     COMMENT '最終ログイン日時',
    `is_deleted`     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '論理削除',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='システムユーザーテーブル';

-- -----------------------------------------------------------
-- 2. dormitory（寮）
-- 来源：02_dormitory_detailed_design.md + Data_Model_Design.md §1
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `dormitory`;
CREATE TABLE `dormitory` (
    `dormitory_id`   VARCHAR(32)   NOT NULL COMMENT '寮ID、PK',
    `dormitory_name` VARCHAR(100)  NOT NULL COMMENT '寮名称',
    `address`        VARCHAR(255)  NOT NULL COMMENT '住所',
    `layout`         VARCHAR(20)   NOT NULL COMMENT '間取り（例：3DK）',
    `dormitory_type` ENUM('MALE','FEMALE') NOT NULL COMMENT '寮種別 — 登録後変更不可 (BR-01)',
    `remarks`        TEXT          NULL     COMMENT '備考',
    `is_deleted`     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '論理削除',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (`dormitory_id`),
    KEY `idx_dormitory_type` (`dormitory_type`),
    UNIQUE KEY `uk_name_address` (`dormitory_name`, `address`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寮テーブル';

-- -----------------------------------------------------------
-- 3. room（部屋）
-- 来源：03_room_detailed_design.md + Data_Model_Design.md §2
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `room`;
CREATE TABLE `room` (
    `room_id`        VARCHAR(32)   NOT NULL COMMENT '部屋ID、PK',
    `dormitory_id`   VARCHAR(32)   NOT NULL COMMENT '寮ID（FK→dormitory）',
    `room_name`      VARCHAR(50)   NOT NULL COMMENT '部屋名称（例：洋室／手前洋室）',
    `area_sqm`       DECIMAL(5,2)  NOT NULL COMMENT '部屋面積（㎡）',
    `capacity`       INT           NOT NULL DEFAULT 1 COMMENT '定員（原則1名、最大4）',
    `is_deleted`     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '論理削除',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (`room_id`),
    KEY `idx_room_dormitory` (`dormitory_id`),
    UNIQUE KEY `uk_dormitory_room_name` (`dormitory_id`, `room_name`),
    CONSTRAINT `fk_room_dormitory` FOREIGN KEY (`dormitory_id`) REFERENCES `dormitory` (`dormitory_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部屋テーブル';

-- -----------------------------------------------------------
-- 4. employee（社員）
-- 来源：04_employee_detailed_design.md + Data_Model_Design.md §3
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `employee`;
CREATE TABLE `employee` (
    `employee_id`    VARCHAR(32)   NOT NULL COMMENT '社員ID、PK',
    `employee_name`  VARCHAR(100)  NOT NULL COMMENT '社員氏名',
    `employee_type`  ENUM('JP_REGULAR','JP_CONTRACT','CN_BUSINESS') NOT NULL COMMENT '社員区分',
    `gender`         ENUM('MALE','FEMALE') NOT NULL COMMENT '性別',
    `is_deleted`     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '論理削除',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (`employee_id`),
    KEY `idx_employee_type` (`employee_type`),
    KEY `idx_employee_gender` (`gender`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社員テーブル';

-- -----------------------------------------------------------
-- 5. occupancy_history（入居履歴）
-- 来源：05_occupancy_detailed_design.md + Data_Model_Design.md §4
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `occupancy_history`;
CREATE TABLE `occupancy_history` (
    `occupancy_id`       VARCHAR(32)   NOT NULL COMMENT '入居履歴ID、PK',
    `employee_id`        VARCHAR(32)   NOT NULL COMMENT '社員ID（FK→employee）',
    `dormitory_id`       VARCHAR(32)   NOT NULL COMMENT '寮ID（FK→dormitory）',
    `room_id`            VARCHAR(32)   NOT NULL COMMENT '部屋ID（FK→room）',
    `move_in_date`       DATE          NOT NULL COMMENT '入寮日',
    `move_out_date`      DATE          NULL     COMMENT '退寮日',
    `move_out_reason`    VARCHAR(255)  NULL     COMMENT '退寮理由',
    `first_use_date`     DATE          NULL     COMMENT '初回利用日（日本社員のみ自動設定、BR-06/07）',
    `is_deleted`         TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '論理削除',
    `created_at`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    `updated_at`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (`occupancy_id`),
    KEY `idx_occ_employee` (`employee_id`),
    KEY `idx_occ_dormitory` (`dormitory_id`),
    KEY `idx_occ_room` (`room_id`),
    KEY `idx_occ_room_period` (`room_id`, `move_in_date`, `move_out_date`),
    KEY `idx_occ_employee_period` (`employee_id`, `move_in_date`, `move_out_date`),
    CONSTRAINT `fk_occ_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`employee_id`),
    CONSTRAINT `fk_occ_dormitory` FOREIGN KEY (`dormitory_id`) REFERENCES `dormitory` (`dormitory_id`),
    CONSTRAINT `fk_occ_room` FOREIGN KEY (`room_id`) REFERENCES `room` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入居履歴テーブル';

-- -----------------------------------------------------------
-- 6. fee（寮費）
-- 来源：08_fee_detailed_design.md + Data_Model_Design.md §6
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `fee`;
CREATE TABLE `fee` (
    `fee_id`             VARCHAR(32)    NOT NULL COMMENT '寮費ID、PK',
    `employee_id`        VARCHAR(32)    NOT NULL COMMENT '社員ID（FK→employee）',
    `occupancy_id`       VARCHAR(32)    NOT NULL COMMENT '入居履歴ID（FK→occupancy_history）',
    `target_ym`          VARCHAR(6)     NOT NULL COMMENT '対象年月（YYYYMM）',
    `calculated_amount`  DECIMAL(10,2)  NOT NULL COMMENT '算出金額',
    `area_sqm`           DECIMAL(5,2)   NOT NULL COMMENT '算出根拠：部屋面積（㎡）',
    `stay_days`          INT            NOT NULL COMMENT '算出根拠：入居日数',
    `unit_price`         DECIMAL(8,2)   NOT NULL COMMENT '算出根拠：単価（円/㎡/日）',
    `status`             ENUM('DRAFT','CONFIRMED') NOT NULL DEFAULT 'DRAFT' COMMENT '確定ステータス',
    `is_deleted`         TINYINT(1)     NOT NULL DEFAULT 0 COMMENT '論理削除',
    `created_at`         DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    `updated_at`         DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (`fee_id`),
    KEY `idx_fee_employee` (`employee_id`),
    KEY `idx_fee_target_ym` (`target_ym`),
    KEY `idx_fee_status` (`status`),
    UNIQUE KEY `uk_employee_target_ym` (`employee_id`, `target_ym`),
    CONSTRAINT `fk_fee_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`employee_id`),
    CONSTRAINT `fk_fee_occupancy` FOREIGN KEY (`occupancy_id`) REFERENCES `occupancy_history` (`occupancy_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寮費テーブル';

-- -----------------------------------------------------------
-- 7. equipment_master（備品マスタ）
-- 来源：09_equipment_detailed_design.md + Data_Model_Design.md §7
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `equipment_master`;
CREATE TABLE `equipment_master` (
    `equipment_id`   VARCHAR(32)   NOT NULL COMMENT '備品ID、PK',
    `equipment_name` VARCHAR(100)  NOT NULL COMMENT '備品名称（ベッド、机、椅子等）',
    `equipment_type` VARCHAR(50)   NOT NULL COMMENT '備品種別（家具/家電/寝具等）',
    `is_deleted`     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '論理削除',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (`equipment_id`),
    KEY `idx_equip_type` (`equipment_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='備品マスタテーブル';

-- -----------------------------------------------------------
-- 8. equipment_process（備品処理）
-- 来源：09_equipment_detailed_design.md + Data_Model_Design.md §8
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `equipment_process`;
CREATE TABLE `equipment_process` (
    `process_id`       VARCHAR(32)   NOT NULL COMMENT '処理ID、PK',
    `occupancy_id`     VARCHAR(32)   NOT NULL COMMENT '入居履歴ID（FK→occupancy_history）',
    `equipment_id`     VARCHAR(32)   NOT NULL COMMENT '備品ID（FK→equipment_master）',
    `process_type`     ENUM('DISPOSE','STORE','REUSE') NOT NULL COMMENT '処理方式（廃棄／保管／次回利用）',
    `storage_location` VARCHAR(255)  NULL     COMMENT '保管場所（process_type=STORE時必須）',
    `status`           VARCHAR(20)   NOT NULL DEFAULT 'IN_PROGRESS' COMMENT 'ステータス（COMPLETED/IN_PROGRESS）',
    `processed_at`     DATETIME      NULL     COMMENT '処理日時',
    `is_deleted`       TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '論理削除',
    `created_at`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    `updated_at`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (`process_id`),
    KEY `idx_ep_occupancy` (`occupancy_id`),
    KEY `idx_ep_equipment` (`equipment_id`),
    KEY `idx_ep_storage` (`storage_location`),
    CONSTRAINT `fk_ep_occupancy` FOREIGN KEY (`occupancy_id`) REFERENCES `occupancy_history` (`occupancy_id`),
    CONSTRAINT `fk_ep_equipment` FOREIGN KEY (`equipment_id`) REFERENCES `equipment_master` (`equipment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='備品処理テーブル';

-- -----------------------------------------------------------
-- 9. import_history（取込履歴）
-- 来源：10_excel_import_detailed_design.md §5.1
-- 注意：本表不含 is_deleted/created_at/updated_at（独立生命周期）
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `import_history`;
CREATE TABLE `import_history` (
    `import_id`      VARCHAR(32)   NOT NULL COMMENT '取込ID、PK',
    `file_name`      VARCHAR(255)  NOT NULL COMMENT 'ファイル名',
    `data_type`      ENUM('DORMITORY','ROOM','OCCUPANCY','FIRST_USE','FEE') NOT NULL COMMENT 'データ種別',
    `total_rows`     INT           NOT NULL COMMENT '総行数',
    `imported_rows`  INT           NULL     DEFAULT 0 COMMENT '取込成功行数',
    `error_rows`     INT           NULL     DEFAULT 0 COMMENT 'エラー行数',
    `status`         ENUM('UPLOADED','VALIDATING','VALIDATED','IMPORTING','COMPLETED','FAILED') NOT NULL DEFAULT 'UPLOADED' COMMENT '状態',
    `error_detail`   JSON          NULL     COMMENT 'エラー詳細',
    `operator`       VARCHAR(100)  NOT NULL COMMENT '操作者',
    `uploaded_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'アップロード日時',
    PRIMARY KEY (`import_id`),
    KEY `idx_import_data_type` (`data_type`),
    KEY `idx_import_status` (`status`),
    KEY `idx_import_uploaded` (`uploaded_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Excel取込履歴テーブル';

-- -----------------------------------------------------------
-- 10. audit_log（操作ログ）
-- 来源：11_audit_detailed_design.md + Data_Model_Design.md §9
-- 注意：Step2 发现 Data_Model_Design 遗漏 action/ip_address/request_id，
--       已按详细设计补充
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `audit_log`;
CREATE TABLE `audit_log` (
    `log_id`         BIGINT         NOT NULL AUTO_INCREMENT COMMENT '日志ID、PK（自動採番）',
    `operation_type` ENUM('OCCUPANCY','FEE','EQUIPMENT') NOT NULL COMMENT '操作类型',
    `action`         VARCHAR(30)    NOT NULL COMMENT '操作动作（MOVE_IN/MOVE_OUT/CONFIRM/UNCONFIRM/CREATE/UPDATE等）',
    `target_id`      VARCHAR(32)    NOT NULL COMMENT '対象ID',
    `target_desc`    VARCHAR(255)   NULL     COMMENT '対象説明',
    `operator`       VARCHAR(100)   NOT NULL COMMENT '操作者',
    `ip_address`     VARCHAR(45)    NULL     COMMENT '操作元IPアドレス',
    `request_id`     VARCHAR(64)    NULL     COMMENT 'リクエストID（トレース用）',
    `before_data`    JSON           NULL     COMMENT '変更前データ',
    `after_data`     JSON           NULL     COMMENT '変更後データ',
    `created_at`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作日時',
    PRIMARY KEY (`log_id`),
    KEY `idx_audit_type_time` (`operation_type`, `created_at`),
    KEY `idx_audit_operator` (`operator`, `created_at`),
    KEY `idx_audit_target` (`target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作ログテーブル';

-- -----------------------------------------------------------
-- VIEW: first_use_summary（初回利用日サマリービュー）
-- 来源：Data_Model_Design.md §5 + 06_first_use_detailed_design.md
-- 说明：数据源为 occupancy_history，本视图为计算视图
-- -----------------------------------------------------------
CREATE OR REPLACE VIEW `first_use_summary` AS
SELECT
    e.employee_id,
    e.employee_name,
    e.employee_type,
    MIN(oh.first_use_date)                         AS first_use_date,
    DATEDIFF(
        COALESCE(MAX(oh.move_out_date), CURDATE()),
        MIN(oh.first_use_date)
    ) + 1                                          AS total_use_days,
    CASE WHEN DATEDIFF(
        COALESCE(MAX(oh.move_out_date), CURDATE()),
        MIN(oh.first_use_date)
    ) + 1 >= 1095 THEN 1 ELSE 0 END                AS warning_flag
FROM employee e
INNER JOIN occupancy_history oh ON e.employee_id = oh.employee_id
WHERE e.employee_type IN ('JP_REGULAR', 'JP_CONTRACT')
  AND oh.first_use_date IS NOT NULL
  AND oh.is_deleted = 0
  AND e.is_deleted = 0
GROUP BY e.employee_id, e.employee_name, e.employee_type;
