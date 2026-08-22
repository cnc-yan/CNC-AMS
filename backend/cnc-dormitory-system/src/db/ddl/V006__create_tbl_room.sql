-- ============================================================
-- DDL: 部屋マスタ (tbl_room)
-- バージョン: V006
-- 説明: 寮内の各部屋情報を管理するテーブル
--        定員・現在入居数・日額寮費などを保持
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: 第7章「データベース概要設計」§7.4.2, docs/db/schema.sql
-- ============================================================
DROP TABLE IF EXISTS tbl_room;

CREATE TABLE tbl_room (
    id                  BIGINT          NOT NULL AUTO_INCREMENT     COMMENT '部屋ID(主キー)',
    dormitory_id        BIGINT          NOT NULL                    COMMENT '所属寮ID(tbl_dormitory.id)',
    room_number         VARCHAR(20)     NOT NULL                    COMMENT '部屋番号',
    capacity            INT             DEFAULT 1                   COMMENT '定員(1名原則)',
    current_occupancy   INT             DEFAULT 0                   COMMENT '現在入居数',
    daily_rate          DECIMAL(10,2)   DEFAULT 0.00                COMMENT '日額寮費',
    room_type           TINYINT         DEFAULT 0                   COMMENT '室区分(0=不明, 1=和室, 2=洋室)',
    ac_type             TINYINT         DEFAULT 0                   COMMENT 'エアコン区分(0=なし, 1=あり)',
    memo1               VARCHAR(255)    DEFAULT NULL                COMMENT 'メモ1',
    memo2               VARCHAR(255)    DEFAULT NULL                COMMENT 'メモ2',
    memo3               VARCHAR(255)    DEFAULT NULL                COMMENT 'メモ3',
    status              TINYINT         DEFAULT 1                   COMMENT '状態(0=利用不可,1=空室,2=入居中,3=予約済,4=清掃中)',
    version             BIGINT          DEFAULT 0                   COMMENT '楽観ロックバージョン(§7.11)',
    create_by           VARCHAR(50)     DEFAULT NULL                COMMENT '作成者',
    create_time         DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '作成日時',
    update_by           VARCHAR(50)     DEFAULT NULL                COMMENT '更新者',
    update_time         DATETIME        DEFAULT CURRENT_TIMESTAMP
                                        ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時(自動更新)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dorm_room (dormitory_id, room_number),
    KEY idx_room_number (room_number),
    KEY idx_room_status (status),
    KEY idx_vacant (status, current_occupancy, capacity),
    CONSTRAINT fk_room_dormitory FOREIGN KEY (dormitory_id) REFERENCES tbl_dormitory(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部屋マスタ';
