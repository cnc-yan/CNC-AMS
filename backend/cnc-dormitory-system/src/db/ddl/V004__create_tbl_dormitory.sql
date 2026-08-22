-- ============================================================
-- DDL: 寮マスタ (tbl_dormitory)
-- バージョン: V004
-- 説明: 社員寮の基本情報を管理するテーブル
--        寮名称・所在地・入居条件などを保持
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: 第7章「データベース概要設計」§7.4.1, docs/db/schema.sql
-- ============================================================
DROP TABLE IF EXISTS tbl_dormitory;

CREATE TABLE tbl_dormitory (
    id              BIGINT          NOT NULL AUTO_INCREMENT     COMMENT '寮ID(主キー)',
    dorm_name       VARCHAR(100)    NOT NULL                    COMMENT '寮名称',
    region          VARCHAR(50)     NOT NULL                    COMMENT '所在地域',
    address         VARCHAR(255)    DEFAULT NULL                COMMENT '住所',
    dorm_condition  VARCHAR(10)     DEFAULT 'ANY'               COMMENT '入居条件(MALE/FEMALE/ANY)',
    total_rooms     INT             DEFAULT 0                   COMMENT '総部屋数',
    memo1           VARCHAR(255)    DEFAULT NULL                COMMENT 'メモ1',
    memo2           VARCHAR(255)    DEFAULT NULL                COMMENT 'メモ2',
    memo3           VARCHAR(255)    DEFAULT NULL                COMMENT 'メモ3',
    status          TINYINT         DEFAULT 1                   COMMENT '状態(0=閉鎖, 1=運用中)',
    version         BIGINT          DEFAULT 0                   COMMENT '楽観ロックバージョン(§7.11)',
    create_by       VARCHAR(50)     DEFAULT NULL                COMMENT '作成者',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '作成日時',
    update_by       VARCHAR(50)     DEFAULT NULL                COMMENT '更新者',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時(自動更新)',
    PRIMARY KEY (id),
    KEY idx_dorm_name (dorm_name),
    KEY idx_region (region),
    KEY idx_dorm_condition (dorm_condition),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寮マスタ';
