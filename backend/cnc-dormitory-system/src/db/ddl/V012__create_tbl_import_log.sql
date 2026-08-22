-- ============================================================
-- DDL: インポートログ (tbl_import_log)
-- バージョン: V012
-- 説明: CSVインポート処理の実行ログを管理するテーブル
--        インポート種別ごとに成功・エラー件数を記録
-- 文字セット: utf8mb4  エンジン: InnoDB
-- 設計根拠: docs/db/schema.sql, ImportLogMapper.xml
-- ============================================================
DROP TABLE IF EXISTS tbl_import_log;

CREATE TABLE tbl_import_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT     COMMENT 'インポートログID(主キー)',
    file_name       VARCHAR(255)    NOT NULL                    COMMENT 'ファイル名',
    import_type     VARCHAR(50)     NOT NULL                    COMMENT 'インポート種別(DORMITORY/ROOM/EMPLOYEE/RESIDENT/BILLING)',
    total_count     INT             DEFAULT 0                   COMMENT '総件数',
    success_count   INT             DEFAULT 0                   COMMENT '成功件数',
    error_count     INT             DEFAULT 0                   COMMENT 'エラー件数',
    error_details   TEXT            DEFAULT NULL                COMMENT 'エラー詳細(JSON)',
    import_status   TINYINT         DEFAULT 0                   COMMENT '状態(0=処理中,1=成功,2=一部失敗,3=失敗)',
    operator_id     VARCHAR(50)     DEFAULT NULL                COMMENT '操作者ID',
    version         BIGINT          DEFAULT 0                   COMMENT '楽観ロックバージョン(§7.11)',
    create_by       VARCHAR(50)     DEFAULT NULL                COMMENT '作成者',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '作成日時',
    update_by       VARCHAR(50)     DEFAULT NULL                COMMENT '更新者',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時(自動更新)',
    PRIMARY KEY (id),
    KEY idx_import_type (import_type),
    KEY idx_import_status (import_status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='インポートログ';
