-- ============================================================
-- DDL: システム設定マスタ (mst_system_config)
-- バージョン: V014
-- 説明: システム全体の設定値をKey-Value形式で管理するテーブル
--        寮費計算ロジック切替・機能ON/OFF等に使用
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: 第7章「データベース概要設計」§7.2
-- ============================================================
DROP TABLE IF EXISTS mst_system_config;

CREATE TABLE mst_system_config (
    id              BIGINT          NOT NULL AUTO_INCREMENT     COMMENT '設定ID(主キー)',
    config_key      VARCHAR(100)    NOT NULL                    COMMENT '設定キー',
    config_value    VARCHAR(500)    NOT NULL                    COMMENT '設定値',
    description     VARCHAR(255)    DEFAULT NULL                COMMENT '設定説明',
    value_type      VARCHAR(20)     DEFAULT 'STRING'            COMMENT '値の型(STRING/INTEGER/BOOLEAN/DECIMAL/JSON)',
    status          TINYINT         DEFAULT 1                   COMMENT '状態(0=無効, 1=有効)',
    version         BIGINT          DEFAULT 0                   COMMENT '楽観ロックバージョン(§7.11)',
    create_by       VARCHAR(50)     DEFAULT NULL                COMMENT '作成者',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '作成日時',
    update_by       VARCHAR(50)     DEFAULT NULL                COMMENT '更新者',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時(自動更新)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_key (config_key),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='システム設定マスタ';
