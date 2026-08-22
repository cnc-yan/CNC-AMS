-- ============================================================
-- DDL: 地域マスタ (mst_region)
-- バージョン: V013
-- 説明: 所在地域のマスタ情報を管理するテーブル
--        tbl_dormitory.region の参照先マスタ
--        将来の地域区分変更や多言語対応に備えた構造
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: 第7章「データベース概要設計」§7.2, §7.7
-- ============================================================
DROP TABLE IF EXISTS mst_region;

CREATE TABLE mst_region (
    id          BIGINT          NOT NULL AUTO_INCREMENT         COMMENT '地域ID(主キー)',
    region_code VARCHAR(20)     NOT NULL                        COMMENT '地域コード',
    region_name VARCHAR(100)    NOT NULL                        COMMENT '地域名称',
    country     VARCHAR(50)     DEFAULT '日本'                  COMMENT '国名(将来の拡張対応)',
    sort_order  INT             DEFAULT 0                       COMMENT '並び順',
    status      TINYINT         DEFAULT 1                       COMMENT '状態(0=無効, 1=有効)',
    version     BIGINT          DEFAULT 0                       COMMENT '楽観ロックバージョン(§7.11)',
    create_by   VARCHAR(50)     DEFAULT NULL                    COMMENT '作成者',
    create_time DATETIME        DEFAULT CURRENT_TIMESTAMP       COMMENT '作成日時',
    update_by   VARCHAR(50)     DEFAULT NULL                    COMMENT '更新者',
    update_time DATETIME        DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP     COMMENT '更新日時(自動更新)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_region_code (region_code),
    KEY idx_region_name (region_name),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='地域マスタ';
