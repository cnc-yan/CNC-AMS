-- ============================================================
-- DDL: 責任者情報 (tbl_dorm_manager)
-- バージョン: V015
-- 説明: 各寮の責任者（寮長）情報を管理するテーブル
--        同一期間に1寮あたり責任者は1名まで
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: 第7章「データベース概要設計」§7.4.5, §7.7
-- ============================================================
DROP TABLE IF EXISTS tbl_dorm_manager;

CREATE TABLE tbl_dorm_manager (
    id              BIGINT          NOT NULL AUTO_INCREMENT     COMMENT '責任者ID(主キー)',
    dormitory_id    BIGINT          NOT NULL                    COMMENT '寮ID(tbl_dormitory.id)',
    employee_id     BIGINT          NOT NULL                    COMMENT '社員ID(tbl_employee.id)',
    start_date      DATE            NOT NULL                    COMMENT '責任者開始日',
    end_date        DATE            DEFAULT NULL                COMMENT '責任者終了日(NULL=現任)',
    status          TINYINT         DEFAULT 1                   COMMENT '状態(0=無効, 1=有効)',
    version         BIGINT          DEFAULT 0                   COMMENT '楽観ロックバージョン(§7.11)',
    create_by       VARCHAR(50)     DEFAULT NULL                COMMENT '作成者',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '作成日時',
    update_by       VARCHAR(50)     DEFAULT NULL                COMMENT '更新者',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時(自動更新)',
    PRIMARY KEY (id),
    KEY idx_dormitory_id (dormitory_id),
    KEY idx_employee_id (employee_id),
    KEY idx_manager_period (dormitory_id, start_date, end_date),
    KEY idx_status (status),
    CONSTRAINT fk_manager_dormitory FOREIGN KEY (dormitory_id) REFERENCES tbl_dormitory(id),
    CONSTRAINT fk_manager_employee FOREIGN KEY (employee_id) REFERENCES tbl_employee(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='責任者情報(同一期間に1寮あたり1名まで)';
