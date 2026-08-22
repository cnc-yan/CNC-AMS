# DD-601 CSV取込機能 詳細設計仕様書

## ドキュメント情報

| 項目 | 内容 |
|------|------|
| 文書ID | DD-601 |
| 機能ID | F601 |
| 機能名 | CSV取込（Import） |
| 版数 | 1.0 |
| 作成日 | 2026/07/23 |

---

## 1. 機能概要

| 項目 | 内容 |
|------|------|
| 機能名 | CSVデータ取込 |
| 画面 | SCR-601 CSV取込画面 |
| 概要 | CSV/Excelファイルをアップロードし、データ検証後に業務テーブルへ一括登録する |
| 利用者 | 管理者、総務担当 |
| 前提条件 | JWT認証済み |
| 事後条件 | 取込結果が表示され、取込ログが記録される |

---

## 2. 業務フロー

```mermaid
flowchart TD
    A[CSV取込画面] --> B[取込種別選択]
    B --> C[ファイル選択]
    C --> D{ファイル形式チェック}
    D -->|NG| E[エラー表示]
    D -->|OK| F[文字コードチェック]
    F -->|NG| E
    F -->|OK| G[ヘッダー検証]
    G -->|NG| E
    G -->|OK| H[データ読込・行解析]
    H --> I{バリデーション}
    I -->|エラー行あり| J[エラー一覧表示]
    I -->|全行OK| K[本登録]
    K --> L[取込結果表示]
    L --> M[取込ログ記録]
```

---

## 3-5. 処理フロー／API設計

```
ImportController → ImportService → (各EntityMapper) → DB → ImportLogMapper
```

| API ID | URI | Method | 説明 |
|--------|-----|--------|------|
| API-601 | `/api/import/upload` | POST | ファイルアップロード・取込 |
| API-602 | `/api/import/logs/{id}` | GET | 取込ログ詳細 |
| API-603 | `/api/import/logs/list` | GET | 取込ログ一覧 |

### パラメータ

| パラメータ | 型 | 説明 |
|-----------|------|------|
| file | MultipartFile | アップロードファイル |
| importType | String | EMPLOYEE/DORMITORY/ROOM/RESIDENT/MANAGER/FIXTURE |
| createBy | String | 実行者 |

---

## 6-7. Request / Response

### リクエスト: `multipart/form-data`

```
POST /api/import/upload
Content-Type: multipart/form-data
file: employee_data.csv
importType: EMPLOYEE
createBy: admin
```

### 取込結果レスポンス

```json
{
    "success": true,
    "data": {
        "importId": 123,
        "importType": "EMPLOYEE",
        "totalRows": 500,
        "successRows": 495,
        "errorRows": 5,
        "errors": [
            {"row": 23, "field": "emp_no", "message": "社員番号が重複しています"},
            {"row": 89, "field": "gender", "message": "性別はMALE/FEMALEで入力してください"}
        ]
    }
}
```

---

## 8. DB設計

### `tbl_import_log`

| カラム | 型 | 説明 |
|--------|------|------|
| id | BIGINT | PK |
| import_type | VARCHAR(30) | 取込種別 |
| file_name | VARCHAR(255) | ファイル名 |
| total_rows | INT | 総行数 |
| success_rows | INT | 成功行数 |
| error_rows | INT | エラー行数 |
| error_detail | TEXT | エラー詳細(JSON) |
| status | TINYINT | 0=失敗, 1=成功, 2=一部成功 |
| create_by | VARCHAR(50) | 作成者 |
| create_time | DATETIME | 作成日時 (DEFAULT CURRENT_TIMESTAMP) |
| update_by | VARCHAR(50) | 更新者 |
| update_time | DATETIME | 更新日時 (ON UPDATE CURRENT_TIMESTAMP) |

### DDL

```sql
CREATE TABLE tbl_import_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '取込ログID',
    import_type VARCHAR(30) NOT NULL COMMENT '取込種別',
    file_name VARCHAR(255) NOT NULL COMMENT 'ファイル名',
    total_rows INT DEFAULT 0 COMMENT '総行数',
    success_rows INT DEFAULT 0 COMMENT '成功行数',
    error_rows INT DEFAULT 0 COMMENT 'エラー行数',
    error_detail TEXT COMMENT 'エラー詳細(JSON)',
    status TINYINT DEFAULT 0 COMMENT '状態(0=失敗,1=成功,2=一部成功)',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '作成者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新者',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='取込ログ';
```

---

## 9. SQL（MyBatis XML）

```xml
<insert id="insertImportLog" useGeneratedKeys="true" keyProperty="id">
    INSERT INTO tbl_import_log (import_type, file_name, total_rows, success_rows, error_rows, error_detail, status, create_by, create_time)
    VALUES (#{importType}, #{fileName}, #{totalRows}, #{successRows}, #{errorRows}, #{errorDetail}, #{status}, #{createBy}, NOW())
</insert>
```

---

## 10. Service設計

| メソッド | 概要 | @Transactional |
|---------|------|---------------|
| `uploadExcel(MultipartFile, importType, createBy)` | ファイル解析→検証→登録→ログ記録 | @Transactional |
| `getImportLog(Long id)` | 取込ログ取得 | readOnly |
| `listImportLogs(ImportLogQueryRequest)` | 取込ログ一覧 | readOnly |

### 取込処理詳細

1. **ファイルチェック**: 拡張子(.csv/.xlsx)、MIMEタイプ、サイズ(最大10MB)、文字コード(UTF-8 BOM)
2. **パース**: Apache POI(Excel) / OpenCSV(CSV) を使用
3. **ヘッダー検証**: 取込種別ごとに期待されるカラムと照合
4. **行バリデーション**: 必須チェック、桁数、日付形式、コード値存在確認
5. **業務チェック**: 重複チェック、FK参照整合性
6. **本登録**: バリデーションOKの行のみINSERT
7. **ログ記録**: 取込結果を tbl_import_log に保存

### 取込種別ごとのカラム定義

| importType | 必須カラム |
|-----------|----------|
| EMPLOYEE | emp_no, emp_name, gender, nationality, hire_date |
| DORMITORY | dorm_name, region |
| ROOM | dormitory_id(or name), room_number |
| RESIDENT | employee_no, room_id(or number), checkin_date |
| MANAGER | dormitory_id, employee_id, start_date |
| FIXTURE | fixture_name, fixture_type |

---

## 11-19. 共通設計準拠

- **Validation**: ファイルサイズ(@Max 10MB)、拡張子チェック
- **Exception**: E4120(ファイル形式不正), E4121(ヘッダー不一致), E4122(データ行数超過)
- **ログ**: INFO(取込開始/完了), WARN(バリデーションエラー件数)
- **トランザクション**: 全行一括（エラー行スキップする場合は行単位ロールバックしない）
- **セキュリティ**: ADMIN/GENERAL のみ、ファイルサイズ制限

### 文字コード対応

- UTF-8 BOM付きを標準
- Shift-JIS ファイルは自動判別して変換（Apache Tika）

---

## 20. テストケース

| No | 分類 | テスト項目 | 期待結果 |
|----|------|-----------|---------|
| 1 | 正常 | 社員CSV取込(全行正常) | 200, 全件成功 |
| 2 | 正常 | 寮CSV取込 | 200 |
| 3 | 正常 | 部屋CSV取込 | 200 |
| 4 | 正常 | 入退寮CSV取込 | 200 |
| 5 | 正常 | Excel(.xlsx)取込 | 200 |
| 6 | 異常 | ファイル形式不正(.exe) | 400, E4120 |
| 7 | 異常 | ヘッダー不一致 | 400, E4121 |
| 8 | 異常 | 必須項目欠落 | 一部エラー行 |
| 9 | 異常 | 重複社員番号 | 一部エラー行 |
| 10 | 異常 | 不正な日付形式 | 一部エラー行 |
| 11 | 異常 | ファイルサイズ超過(>10MB) | 400 |
| 12 | 境界 | 空ファイル | 400 |
| 13 | 境界 | 1行のみ | 200 |
| 14 | 境界 | 10000行 | 200, 60秒以内 |
| 15 | 境界 | Shift-JISファイル | 200, 自動変換 |
| 16 | 権限 | 閲覧者取込不可 | 403 |
| 17 | 性能 | 10000件60秒以内 | Pass |
| 18 | ログ | 取込ログ記録 | 確認 |
| 19 | ログ | エラー詳細保存 | 確認 |
| 20 | 連携 | 取込後一覧に反映 | 確認 |
