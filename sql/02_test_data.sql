-- ============================================================
-- 寮管理システム 测试数据 SQL（每表5条）
-- 生成日：2026-06-06
-- 可直接在 Navicat 执行
-- ============================================================

-- -----------------------------------------------------------
-- sys_user（5条）
-- -----------------------------------------------------------
INSERT INTO `sys_user` (`user_id`, `username`, `password_hash`, `display_name`, `role`, `status`, `last_login_at`) VALUES
('U001', 'admin',          '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '管理者太郎',   'ADMIN',   'ACTIVE', '2026-06-01 08:00:00'),
('U002', 'manager_yamada', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '山田花子',     'MANAGER', 'ACTIVE', '2026-06-01 09:00:00'),
('U003', 'hr_suzuki',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '鈴木一郎',     'HR',      'ACTIVE', '2026-06-02 10:30:00'),
('U004', 'finance_sato',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '佐藤恵子',     'FINANCE', 'ACTIVE', '2026-06-01 11:00:00'),
('U005', 'staff_tanaka',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '田中実',       'STAFF',   'DISABLED', NULL);

-- -----------------------------------------------------------
-- dormitory（5条）
-- -----------------------------------------------------------
INSERT INTO `dormitory` (`dormitory_id`, `dormitory_name`, `address`, `layout`, `dormitory_type`, `remarks`) VALUES
('D001', '東京第一寮',   '東京都新宿区西新宿1-1-1',   '3DK',  'MALE',   'JR新宿駅徒歩5分'),
('D002', '東京第二寮',   '東京都品川区東五反田2-2-2', '2LDK', 'FEMALE', '五反田駅徒歩8分'),
('D003', '大阪第一寮',   '大阪府大阪市北区梅田3-3-3', '3DK',  'MALE',   '大阪駅徒歩10分'),
('D004', '東京女子寮',   '東京都目黒区自由が丘4-4-4', '2DK',  'FEMALE', '自由が丘駅徒歩3分'),
('D005', '大阪第二寮',   '大阪府大阪市中央区本町5-5-5', '3LDK', 'FEMALE', NULL);

-- -----------------------------------------------------------
-- room（5条 — 每个 dormitory 1间）
-- -----------------------------------------------------------
INSERT INTO `room` (`room_id`, `dormitory_id`, `room_name`, `area_sqm`, `capacity`) VALUES
('R001', 'D001', '洋室',     14.50, 1),
('R002', 'D001', '手前洋室', 12.00, 1),
('R003', 'D002', '洋室',     16.00, 1),
('R004', 'D003', '和室',     10.00, 1),
('R005', 'D004', '洋室',     13.50, 1);

-- -----------------------------------------------------------
-- employee（5条）
-- -----------------------------------------------------------
INSERT INTO `employee` (`employee_id`, `employee_name`, `employee_type`, `gender`) VALUES
('E001', '山田太郎',   'JP_REGULAR',  'MALE'),
('E002', '佐藤花子',   'JP_REGULAR',  'FEMALE'),
('E003', '李偉',       'CN_BUSINESS', 'MALE'),
('E004', '鈴木一郎',   'JP_CONTRACT', 'MALE'),
('E005', '田中真由美', 'JP_REGULAR',  'FEMALE');

-- -----------------------------------------------------------
-- occupancy_history（5条）
-- -----------------------------------------------------------
INSERT INTO `occupancy_history` (`occupancy_id`, `employee_id`, `dormitory_id`, `room_id`, `move_in_date`, `move_out_date`, `move_out_reason`, `first_use_date`) VALUES
('O202604001', 'E001', 'D001', 'R001', '2026-04-01', NULL,       NULL,        '2026-04-01'),
('O202605001', 'E002', 'D002', 'R003', '2026-05-01', NULL,       NULL,        '2026-05-01'),
('O202603001', 'E003', 'D003', 'R004', '2026-03-01', '2026-05-31', '帰国',    NULL),
('O202601001', 'E004', 'D001', 'R002', '2026-01-15', NULL,       NULL,        '2026-01-15'),
('O202602001', 'E005', 'D004', 'R005', '2026-02-01', '2026-06-30', '転勤',    '2026-02-01');

-- -----------------------------------------------------------
-- fee（5条）
-- -----------------------------------------------------------
INSERT INTO `fee` (`fee_id`, `employee_id`, `occupancy_id`, `target_ym`, `calculated_amount`, `area_sqm`, `stay_days`, `unit_price`, `status`) VALUES
('F202604001', 'E001', 'O202604001', '202604', 87000.00,  14.50, 30, 200.00, 'CONFIRMED'),
('F202605001', 'E001', 'O202604001', '202605', 89900.00,  14.50, 31, 200.00, 'CONFIRMED'),
('F202605002', 'E002', 'O202605001', '202605', 99200.00,  16.00, 31, 200.00, 'DRAFT'),
('F202601001', 'E004', 'O202601001', '202601', 40800.00,  12.00, 17, 200.00, 'CONFIRMED'),
('F202602001', 'E005', 'O202602001', '202602', 75600.00,  13.50, 28, 200.00, 'CONFIRMED');

-- -----------------------------------------------------------
-- equipment_master（5条）
-- -----------------------------------------------------------
INSERT INTO `equipment_master` (`equipment_id`, `equipment_name`, `equipment_type`) VALUES
('EQ001', 'シングルベッド', '家具'),
('EQ002', '机',             '家具'),
('EQ003', '椅子',           '家具'),
('EQ004', '冷蔵庫',         '家電'),
('EQ005', '布団セット',     '寝具');

-- -----------------------------------------------------------
-- equipment_process（5条）
-- -----------------------------------------------------------
INSERT INTO `equipment_process` (`process_id`, `occupancy_id`, `equipment_id`, `process_type`, `storage_location`, `status`, `processed_at`) VALUES
('EP001', 'O202603001', 'EQ001', 'STORE',   '倉庫A-1', 'COMPLETED',    '2026-06-01 10:00:00'),
('EP002', 'O202603001', 'EQ002', 'REUSE',   NULL,       'COMPLETED',    '2026-06-01 10:30:00'),
('EP003', 'O202603001', 'EQ004', 'STORE',   '倉庫B-3', 'COMPLETED',    '2026-06-01 11:00:00'),
('EP004', 'O202602001', 'EQ001', 'DISPOSE', NULL,       'COMPLETED',    '2026-07-01 09:00:00'),
('EP005', 'O202602001', 'EQ005', 'STORE',   '倉庫A-2', 'IN_PROGRESS',  NULL);

-- -----------------------------------------------------------
-- import_history（5条）
-- -----------------------------------------------------------
INSERT INTO `import_history` (`import_id`, `file_name`, `data_type`, `total_rows`, `imported_rows`, `error_rows`, `status`, `error_detail`, `operator`, `uploaded_at`) VALUES
('IMP202606001', '寮マスタ_2026.xlsx',        'DORMITORY',  15, 15, 0, 'COMPLETED', NULL,                                                                                 'admin',          '2026-06-01 09:00:00'),
('IMP202606002', '部屋情報_2026.xlsx',        'ROOM',       45, 43, 2, 'COMPLETED', '[{"row":5,"field":"capacity","value":"0","message":"定員は1以上である必要があります"}]', 'manager_yamada', '2026-06-02 10:00:00'),
('IMP202606003', '入居履歴_2026Q1.xlsx',      'OCCUPANCY',  30, 30, 0, 'COMPLETED', NULL,                                                                                 'admin',          '2026-06-03 11:00:00'),
('IMP202606004', '社員マスタ.xlsx',           'FIRST_USE',  10,  0, 0, 'FAILED',    '[{"row":1,"field":"employeeId","message":"社員ID E999 がemployeeテーブルに存在しません"}]', 'admin',          '2026-06-04 14:00:00'),
('IMP202606005', '寮費_202605.xlsx',          'FEE',        35,  0, 0, 'UPLOADED',  NULL,                                                                                 'finance_sato',   '2026-06-05 16:30:00');

-- -----------------------------------------------------------
-- audit_log（5条）
-- -----------------------------------------------------------
INSERT INTO `audit_log` (`log_id`, `operation_type`, `action`, `target_id`, `target_desc`, `operator`, `ip_address`, `request_id`, `before_data`, `after_data`, `created_at`) VALUES
(1, 'OCCUPANCY', 'MOVE_IN',  'O202604001', '山田太郎 入居 - 東京第一寮 洋室',      'admin',          '192.168.1.100', 'req-abc001', NULL, '{"employeeId":"E001","dormitoryId":"D001","roomId":"R001","moveInDate":"2026-04-01"}', '2026-04-01 09:00:00'),
(2, 'OCCUPANCY', 'MOVE_OUT', 'O202603001', '李偉 退寮 - 大阪第一寮 和室',          'manager_yamada', '192.168.1.101', 'req-abc002', '{"moveOutDate":null}', '{"moveOutDate":"2026-05-31","moveOutReason":"帰国"}', '2026-05-31 17:00:00'),
(3, 'FEE',       'CONFIRM',  'F202604001', '山田太郎 2026年4月 寮費確定',           'finance_sato',   '192.168.1.102', 'req-abc003', '{"status":"DRAFT"}', '{"status":"CONFIRMED"}', '2026-05-15 10:30:00'),
(4, 'EQUIPMENT', 'CREATE',   'EP001',      '備品処理: シングルベッド → 保管 (倉庫A-1)', 'staff_tanaka',   '192.168.1.103', 'req-abc004', NULL, '{"equipmentId":"EQ001","processType":"STORE","storageLocation":"倉庫A-1"}', '2026-06-01 10:00:00'),
(5, 'OCCUPANCY', 'MOVE_IN',  'O202605001', '佐藤花子 入居 - 東京第二寮 洋室',      'admin',          '192.168.1.100', 'req-abc005', NULL, '{"employeeId":"E002","dormitoryId":"D002","roomId":"R003","moveInDate":"2026-05-01"}', '2026-05-01 08:30:00');
