# DD-602 CSV出力機能 詳細設計仕様書

## ドキュメント情報

| 項目 | 内容 |
|------|------|
| 文書ID | DD-602 |
| 機能ID | F602 |
| 機能名 | CSV出力（Export） |
| 版数 | 1.0 |
| 作成日 | 2026/07/23 |

---

## 1. 機能概要

| 項目 | 内容 |
|------|------|
| 機能名 | CSVデータ出力 |
| 画面 | SCR-602 CSV出力画面 |
| 概要 | 検索条件に一致するデータをCSV形式でダウンロードする |
| 利用者 | 管理者、総務担当、閲覧者 |
| 前提条件 | JWT認証済み |
| 事後条件 | CSVファイルがダウンロードされ、操作ログが記録される |

---

## 2. 業務フロー

```mermaid
flowchart TD
    A[CSV出力画面] --> B[出力種別選択]
    B --> C[検索条件入力]
    C --> D[CSV出力API]
    D --> E[データ取得・CSV変換]
    E --> F[ファイルダウンロード]
    F --> G[操作ログ記録]
```

---

## 3-5. 処理フロー／API設計

```
ImportController(exportCsv) → ExportService → (各Mapper) → CSV生成 → Response(Streaming)
```

| API ID | URI | Method | 説明 |
|--------|-----|--------|------|
| API-602 | `/api/import/export` | GET | CSVエクスポート |

### パラメータ

| パラメータ | 説明 |
|-----------|------|
| exportType | DORMITORY/ROOM/RESIDENT/VACANCY/MANAGER/RENT/FIXTURE/CALENDAR |
| billingMonth | 寮費出力時の対象月 |
| dormitoryId | 寮指定 |
| region | 地域指定 |

---

## 6-7. Response

- Content-Type: `text/csv;charset=UTF-8`
- Content-Disposition: `attachment; filename="dormitory_list_20260801.csv"`
- BOM: `\uFEFF`（Excelでの文字化け防止）

### CSVフォーマット

```csv
社員番号,氏名,所属,性別,国籍,入社日
E001,山田太郎,総務部,男性,日本,2020-04-01
E002,李梅,開発部,女性,中国,2021-06-15
```

### CSV出力仕様

| 項目 | 設定 |
|------|------|
| 文字コード | UTF-8 BOM付き |
| 区切り文字 | カンマ(,) |
| 文字列囲み | ダブルクォーテーション(") |
| 改行コード | CRLF |
| ヘッダー行 | 1行目に出力 |
| 日付形式 | YYYY/MM/DD |

---

## 10. Service設計

| メソッド | 概要 |
|---------|------|
| `exportCsv(exportType, params, response)` | 種別に応じたデータ取得→CSV生成→ストリーミング出力 |

### 出力種別ごとのデータ取得

| exportType | 取得Mapper | 主なカラム |
|-----------|-----------|----------|
| DORMITORY | DormitoryMapper | dorm_name, region, address, dorm_condition |
| ROOM | RoomMapper | dormitory_name, room_number, capacity, status |
| RESIDENT | ResidentRecordMapper | emp_no, emp_name, dormitory_name, room_number, checkin_date, checkout_date |
| VACANCY | RoomMapper(vacant) | dormitory_name, room_number, capacity, status |
| MANAGER | DormManagerMapper | dormitory_name, employee_name, start_date, end_date |
| RENT | BillingMapper | employee_name, billing_month, days_count, amount |
| FIXTURE | FixtureMapper | fixture_name, fixture_type, room_number, status |
| CALENDAR | CalendarService | カレンダー形式のCSV（部屋×日付） |

---

## 11-19. 共通設計準拠

- **セキュリティ**: 全ロール出力可。操作ログ記録
- **性能**: ストリーミング出力（全件メモリ展開しない）。大量データ時はバックグラウンドジョブ化を将来検討
- **ログ**: INFO（出力種別、件数、実行者）

### CSV生成ライブラリ

- OpenCSV を使用（StatefulBeanToCsv でBean→CSVマッピング）

---

## 20. テストケース

| No | 分類 | テスト項目 | 期待結果 |
|----|------|-----------|---------|
| 1 | 正常 | 寮一覧CSV出力 | 200, CSVダウンロード |
| 2 | 正常 | 社員一覧CSV出力 | 200 |
| 3 | 正常 | 入退寮履歴CSV出力 | 200 |
| 4 | 正常 | 空室一覧CSV出力 | 200 |
| 5 | 正常 | 寮費一覧CSV出力 | 200 |
| 6 | 正常 | カレンダーCSV出力 | 200 |
| 7 | 異常 | 不正なexportType | 400 |
| 8 | 境界 | 0件データ出力 | 200, ヘッダーのみ |
| 9 | 境界 | 大量データ(50000件) | 200, 30秒以内 |
| 10 | 文字 | 日本語文字化けなし | UTF-8 BOM確認 |
| 11 | 文字 | カンマ含む文字列 | ダブルクォート囲み |
| 12 | 文字 | ダブルクォート含む文字列 | エスケープ("") |
| 13 | 権限 | 全ロール出力可 | 200 |
| 14 | ログ | 操作ログ記録 | 確認 |
| 15 | 性能 | ストリーミング出力 | メモリ使用量一定 |
