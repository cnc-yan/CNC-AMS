# CNC-DMS 詳細設計仕様書 索引

## 概要

本書はCNC-DMS（寮管理システム）の詳細設計仕様書のマスタ索引である。
各機能の詳細設計仕様書へのリンクと対応関係を一覧化する。

---

## 文書一覧

| 文書ID | 機能ID | 機能名 | 画面ID | ファイル名 |
|--------|--------|--------|--------|-----------|
| DD-001 | F001 | ログイン機能 | SCR-001 | [DD-001_ログイン機能_詳細設計.md](DD-001_ログイン機能_詳細設計.md) |
| DD-101 | F101 | 寮管理機能 | SCR-101,102 | [DD-101_寮管理機能_詳細設計.md](DD-101_寮管理機能_詳細設計.md) |
| DD-201 | F201 | 部屋管理機能 | SCR-201,202 | [DD-201_部屋管理機能_詳細設計.md](DD-201_部屋管理機能_詳細設計.md) |
| DD-301 | F301 | 入退寮管理機能 | SCR-301,302 | [DD-301_入退寮管理機能_詳細設計.md](DD-301_入退寮管理機能_詳細設計.md) |
| DD-302 | F302 | カレンダー表示機能 | SCR-303 | [DD-302_カレンダー表示機能_詳細設計.md](DD-302_カレンダー表示機能_詳細設計.md) |
| DD-303 | F303 | 空室管理機能 | SCR-304 | [DD-303_空室管理機能_詳細設計.md](DD-303_空室管理機能_詳細設計.md) |
| DD-304 | F304 | 責任者管理機能 | SCR-305 | [DD-304_責任者管理機能_詳細設計.md](DD-304_責任者管理機能_詳細設計.md) |
| DD-401 | F401 | 寮費管理機能 | SCR-401 | [DD-401_寮費管理機能_詳細設計.md](DD-401_寮費管理機能_詳細設計.md) |
| DD-501 | F501 | 備品管理機能 | SCR-501 | [DD-501_備品管理機能_詳細設計.md](DD-501_備品管理機能_詳細設計.md) |
| DD-601 | F601 | CSV取込機能 | SCR-601 | [DD-601_CSV取込機能_詳細設計.md](DD-601_CSV取込機能_詳細設計.md) |
| DD-602 | F602 | CSV出力機能 | SCR-602 | [DD-602_CSV出力機能_詳細設計.md](DD-602_CSV出力機能_詳細設計.md) |
| DD-701 | F701 | 印刷機能 | SCR-701 | [DD-701_印刷機能_詳細設計.md](DD-701_印刷機能_詳細設計.md) |
| DD-801 | F801 | 所属管理機能 | SCR-901内 | [DD-801_所属管理機能_詳細設計.md](DD-801_所属管理機能_詳細設計.md) |
| DD-901 | F901,F002 | 共通機能・システム設定 | SCR-002,901 | [DD-901_共通機能_システム設定_詳細設計.md](DD-901_共通機能_システム設定_詳細設計.md) |

---

## 文書テンプレート（20章構成）

各詳細設計仕様書は以下の20章構成で統一されている：

1. 機能概要
2. 業務フロー（Mermaid）
3. 処理フロー（シーケンス図）
4. クラス構成
5. API設計
6. Request
7. Response
8. DB設計（DDL含む）
9. SQL（MyBatis XML）
10. Service設計
11. Mapper設計
12. Entity
13. DTO
14. VO
15. Validation
16. Exception
17. ログ
18. トランザクション
19. セキュリティ
20. テストケース（10～30件）

---

## 関連ドキュメント

| ドキュメント | パス |
|-------------|------|
| 基本設計仕様書 | `docs/architecture/寮管理システム基本設計仕様書.md` |
| API仕様書 | `docs/api/API_SPECIFICATION.md` |
| 機能ツリー構造 | `references/BD/dorm_management_system_tree_structure.md` |
| DBスキーマ | `docs/db/schema.sql` |
| MVPスコープ | `docs/mvp/mvp-scope.md` |
| QAチェックルール | `rules/詳細設計_QAチェックルール.md` |
| 設計エージェント定義 | `agents/AI駆動開発_詳細設計エージェント.md` |

---

## テーブル一覧との対応

| テーブル名 | 関連DD |
|-----------|--------|
| tbl_user | DD-001, DD-901 |
| tbl_department | DD-801 |
| tbl_employee | DD-301, DD-601 |
| tbl_dormitory | DD-101 |
| tbl_room | DD-201, DD-303 |
| tbl_resident_record | DD-301, DD-302, DD-401 |
| tbl_dorm_manager | DD-304 |
| tbl_billing | DD-401 |
| tbl_fixture | DD-501 |
| tbl_fixture_inventory | DD-501 |
| tbl_fixture_storage | DD-501 |
| tbl_import_log | DD-601 |
| tbl_operation_log | DD-901 |
| tbl_change_history | DD-901 |
| mst_region | DD-901 |
| mst_system_config | DD-901 |

---

## API一覧との対応

| API ID | URI | Method | 関連DD |
|--------|-----|--------|--------|
| API-001 | /api/auth/login | POST | DD-001 |
| API-101～105 | /api/dormitories/** | GET/POST/PUT/DELETE | DD-101 |
| API-201～206 | /api/rooms/** | GET/POST/PUT/DELETE | DD-201 |
| API-301～307 | /api/resident-records/** | GET/POST/PUT/DELETE | DD-301 |
| API-304 | /api/calendar/occupancy | GET | DD-302 |
| API-305～307 | /api/vacancy/** | GET | DD-303 |
| API-401～403 | /api/managers/** | GET/PUT | DD-304 |
| API-501～502 | /api/rents/** | POST/GET | DD-401 |
| API-511～531 | /api/fixtures/** | GET/POST/PUT | DD-501 |
| API-601～603 | /api/import/** | POST/GET | DD-601,602 |
| API-701～709 | /api/reports/** | GET | DD-701 |
| API-801～805 | /api/departments/** | GET/POST/PUT/DELETE | DD-801 |
| API-911～941 | /api/operation-logs/**, /api/user/**, /api/system-configs/** | GET/POST/PUT/DELETE | DD-901 |

---

## 品質保証

| 項目 | 結果 |
|------|------|
| QAチェック実施日 | 2026/07/23 |
| 再チェック実施日 | 2026/07/23 |
| 最終品質スコア | 92/100 |
| A率 | 92.7% |
| C項目 | 0件（全件修正済） |
| NG項目 | 0件 |
| 判定 | 合格 ✅ |
