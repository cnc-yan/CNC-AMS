-- ============================================================
-- DDL: ユーザー表 (tbl_user)
-- バージョン: V001
-- 説明: システムログインユーザーを管理するテーブル
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: 第7章「データベース概要設計」§7.4, docs/db/schema.sql
-- ============================================================
DROP TABLE IF EXISTS tbl_user;

CREATE TABLE tbl_user (
    userid      VARCHAR(50)     NOT NULL                        COMMENT 'ユーザーID(主キー)',
    password    VARCHAR(100)    NOT NULL                        COMMENT 'パスワード(BCryptハッシュ)',
    userName    VARCHAR(100)    NOT NULL                        COMMENT 'ユーザー名',
    enabled     BOOLEAN         NOT NULL DEFAULT TRUE           COMMENT '有効フラグ',
    create_by   VARCHAR(50)     DEFAULT NULL                    COMMENT '作成者',
    create_time DATETIME        DEFAULT CURRENT_TIMESTAMP       COMMENT '作成日時',
    update_by   VARCHAR(50)     DEFAULT NULL                    COMMENT '更新者',
    update_time DATETIME        DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP     COMMENT '更新日時(自動更新)',
    PRIMARY KEY (userid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ユーザー表';
