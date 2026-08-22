-- ============================================================
-- DDL: 変更履歴 (tbl_change_history)
-- バージョン: V016
-- 説明: 業務データの変更履歴を統一的に管理するテーブル
--        操作前後のデータをJSON形式で保持し、全テーブルの
--        変更追跡を一元的に行う
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: 第7章「データベース概要設計」§7.4.8, §7.10
-- ============================================================
DROP TABLE IF EXISTS tbl_change_history;

CREATE TABLE tbl_change_history (
    id              BIGINT          NOT NULL AUTO_INCREMENT     COMMENT '履歴ID(主キー)',
    table_name      VARCHAR(50)     NOT NULL                    COMMENT '変更対象テーブル名',
    record_id       BIGINT          NOT NULL                    COMMENT '変更対象レコードID',
    operation_type  VARCHAR(20)     NOT NULL                    COMMENT '操作種別(INSERT/UPDATE/DELETE)',
    before_data     TEXT            DEFAULT NULL                COMMENT '変更前データ(JSON)',
    after_data      TEXT            DEFAULT NULL                COMMENT '変更後データ(JSON)',
    changed_by      VARCHAR(50)     DEFAULT NULL                COMMENT '変更者',
    changed_at      DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '変更日時',
    version         BIGINT          DEFAULT 0                   COMMENT '楽観ロックバージョン(§7.11)',
    create_by       VARCHAR(50)     DEFAULT NULL                COMMENT '作成者',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '作成日時',
    update_by       VARCHAR(50)     DEFAULT NULL                COMMENT '更新者',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時(自動更新)',
    PRIMARY KEY (id),
    KEY idx_table_record (table_name, record_id),
    KEY idx_operation_type (operation_type),
    KEY idx_changed_by (changed_by),
    KEY idx_changed_at (changed_at),
    KEY idx_table_operation (table_name, operation_type, changed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='変更履歴(全テーブルの変更追跡)';
