-- ============================================================
-- DDL: tbl_fixture_inventory の外部キー制約削除
-- 版本: V017
-- 说明: 備品機能未実装のため、入居履歴削除を妨げる fk_inventory_resident を削除
-- ============================================================

ALTER TABLE tbl_fixture_inventory DROP FOREIGN KEY fk_inventory_resident;
