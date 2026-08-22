-- ============================================================
-- DDL: 社員表 (tbl_employee)
-- バージョン: V003
-- 説明: 寮を利用する社員情報を管理するテーブル
--        日本社員・中国出張社員の両方を管理
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: 第7章「データベース概要設計」§7.4.3, docs/db/schema.sql
-- ============================================================
DROP TABLE IF EXISTS tbl_employee;

CREATE TABLE tbl_employee (
    id              BIGINT          NOT NULL AUTO_INCREMENT     COMMENT '社員ID(主キー)',
    emp_no          VARCHAR(50)     NOT NULL                    COMMENT '社員番号',
    emp_name        VARCHAR(100)    NOT NULL                    COMMENT '氏名',
    gender          VARCHAR(10)     NOT NULL                    COMMENT '性別(MALE/FEMALE)',
    nationality     VARCHAR(30)     NOT NULL                    COMMENT '国籍',
    dept_id         BIGINT          DEFAULT NULL                COMMENT '所属部門ID(tbl_department.id)',
    first_use_date  DATE            DEFAULT NULL                COMMENT '初回利用日(日本社員のみ管理対象)',
    phone           VARCHAR(20)     DEFAULT NULL                COMMENT '電話番号',
    email           VARCHAR(100)    DEFAULT NULL                COMMENT 'メールアドレス',
    hire_date       DATE            NOT NULL                    COMMENT '入社日',
    resign_date     DATE            DEFAULT NULL                COMMENT '退職日',
    emp_status      TINYINT         DEFAULT 1                   COMMENT '状態(0=退職, 1=在職)',
    version         BIGINT          DEFAULT 0                   COMMENT '楽観ロックバージョン(§7.11)',
    create_by       VARCHAR(50)     DEFAULT NULL                COMMENT '作成者',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '作成日時',
    update_by       VARCHAR(50)     DEFAULT NULL                COMMENT '更新者',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時(自動更新)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_emp_no (emp_no),
    KEY idx_dept_id (dept_id),
    KEY idx_emp_name (emp_name),
    KEY idx_emp_status (emp_status),
    KEY idx_nationality (nationality),
    CONSTRAINT fk_employee_department FOREIGN KEY (dept_id) REFERENCES tbl_department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社員表';
