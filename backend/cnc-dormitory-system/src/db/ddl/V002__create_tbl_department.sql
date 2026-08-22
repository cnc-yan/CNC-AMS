-- ============================================================
-- DDL: 部門表 (tbl_department)
-- バージョン: V002
-- 説明: 所属部門（会社組織）を管理するマスタテーブル
--        親子階層構造を持ち、parent_idで自己参照する
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: 第7章「データベース概要設計」§7.4.3, docs/db/schema.sql
-- ============================================================
DROP TABLE IF EXISTS tbl_department;

CREATE TABLE tbl_department (
    id          BIGINT          NOT NULL AUTO_INCREMENT         COMMENT '部門ID(主キー)',
    dept_code   VARCHAR(50)     NOT NULL                        COMMENT '部門コード',
    dept_name   VARCHAR(100)    NOT NULL                        COMMENT '部門名',
    region      VARCHAR(50)     DEFAULT NULL                    COMMENT '所在地域',
    parent_id   BIGINT          DEFAULT NULL                    COMMENT '親部門ID(自己参照)',
    sort_order  INT             DEFAULT 0                       COMMENT '並び順',
    status      TINYINT         DEFAULT 1                       COMMENT '状態(0=無効, 1=有効)',
    version     BIGINT          DEFAULT 0                       COMMENT '楽観ロックバージョン(§7.11)',
    create_by   VARCHAR(50)     DEFAULT NULL                    COMMENT '作成者',
    create_time DATETIME        DEFAULT CURRENT_TIMESTAMP       COMMENT '作成日時',
    update_by   VARCHAR(50)     DEFAULT NULL                    COMMENT '更新者',
    update_time DATETIME        DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP     COMMENT '更新日時(自動更新)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dept_code (dept_code),
    KEY idx_parent_id (parent_id),
    KEY idx_region (region),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部門表';
