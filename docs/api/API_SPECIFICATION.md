# CNC-DMS 寮管理システム API 仕様書

## 共通仕様

### Base URL
```
http://localhost:8080
```

### 認証方式
- **JWT Bearer Token**
- ログイン API で取得したトークンを `Authorization: Bearer <token>` ヘッダーに設定
- 認証不要パス: `/api/auth/**`, `/test/**`

### 共通レスポンス形式

```java
// Result<T> クラス
class Result<T> {
    int code;       // HTTPステータスコード（200=成功, 400=失敗）
    String message; // メッセージ
    T data;         // レスポンスデータ
}
```

#### 成功レスポンス
```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

#### 失敗レスポンス
```json
{
  "code": 400,
  "message": "エラーメッセージ",
  "data": null
}
```

#### ページングレスポンス（data内）
```json
{
  "pageNum": 1,
  "pageSize": 10,
  "total": 100,
  "totalPage": 10,
  "list": [ ... ]
}
```

### HTTP ステータスコード
| コード | 説明 |
|--------|------|
| 200 | 成功（code=200） |
| 400 | バリデーションエラー / 業務例外（code=400） |
| 401 | 未認証（トークンなし/期限切れ） |
| 403 | 認可エラー（権限不足） |
| 404 | リソース未検出 |
| 409 | 楽観ロック競合 |
| 500 | サーバー内部エラー |

### 日付形式
- **日付**: `yyyy-MM-dd`（例: `2026-06-13`）
- **日時**: `yyyy-MM-dd'T'HH:mm:ss`（例: `2026-06-13T10:30:00`）

---

## 1. 認証 API

### 1.1 ログイン

ユーザー認証を行い、JWT トークンを取得する。

```
POST /api/auth/login
```

**認証**: 不要

**Request Body**:
```json
{
  "userid": "admin",
  "password": "admin123"
}
```
> **補足**: `userid` の代わりに `username` も使用可能（`@JsonSetter("username")` でマッピング）

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| userid | String | ✅ | ログインID（`username` でも可） |
| password | String | ✅ | パスワード |

**Response (成功)**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "success": true,
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "admin",
    "message": "ログイン成功"
  }
}
```

**Response (失敗)**:
```json
{
  "code": 400,
  "message": "ユーザーが存在しません",
  "data": null
}
```

---

### 1.2 現在のユーザー情報取得

ログイン中のユーザー情報を取得する。

```
GET /api/auth/me
```

**認証**: 不要（トークンなしの場合は未認証としてレスポンス）

**Response (認証済み)**:
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "username": "admin",
    "userName": "管理者",
    "userid": "admin"
  }
}
```

**Response (未認証)**:
```json
{
  "code": 400,
  "message": "未ログインまたはトークン期限切れ",
  "data": null
}
```

---

## 2. ユーザー管理 API

### 2.1 ユーザー検索（単一）

ユーザーIDを指定してユーザー情報を取得する。

```
GET /api/user?user_id={user_id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| user_id | String | ✅ | ユーザーID |

**Response**:
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "userid": "admin",
    "password": "admin123",
    "userName": "管理者",
    "enabled": true,
    "createBy": "system",
    "createTime": "2026-01-01T00:00:00",
    "updateBy": "system",
    "updateTime": "2026-06-13T10:00:00"
  }
}
```

---

### 2.2 ユーザー一覧検索

ユーザーIDを指定してユーザーをページング検索する。

```
GET /api/user/list?userid=&pageNum=1&pageSize=10
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| userid | String | - | ユーザーID（部分一致） |
| pageNum | Integer | - | ページ番号（デフォルト: 1） |
| pageSize | Integer | - | 1ページの件数（デフォルト: 10） |

**Response**: `Result<PageResponse<User>>`

---

### 2.3 ユーザー作成

新規ユーザーを作成する。

```
POST /api/user
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "userid": "newuser",
  "password": "password123",
  "userName": "新規ユーザー",
  "enabled": true,
  "createBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| userid | String | ✅ | ユーザーID（一意） |
| password | String | ✅ | パスワード |
| userName | String | ✅ | ユーザー名 |
| enabled | Boolean | - | 有効状態（デフォルト: true） |
| createBy | String | - | 作成者 |

**Response**: `Result<String>`

---

### 2.4 ユーザー更新

ユーザー情報を更新する。

```
PUT /api/user/update
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "userid": "newuser",
  "userName": "更新ユーザー",
  "enabled": true,
  "updateBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| userid | String | ✅ | ユーザーID |
| userName | String | - | ユーザー名 |
| enabled | Boolean | - | 有効状態 |
| updateBy | String | - | 更新者 |

**Response**: `Result<String>`

---

### 2.5 ユーザー削除（単一）

ユーザーを削除する。

```
DELETE /api/user?user_id={user_id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| user_id | String | ✅ | 削除するユーザーID |

**Response**: `Result<String>`

---

## 3. 部門管理 API

### 3.1 部門検索（単一）

```
GET /api/departments/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 部門ID |

**Response**: `Result<Department>`

---

### 3.2 部門一覧検索

```
GET /api/departments/list?deptCode=&deptName=&region=&status=&pageNum=1&pageSize=10
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| deptCode | String | - | 部門コード（部分一致） |
| deptName | String | - | 部門名（部分一致） |
| region | String | - | 地域（完全一致） |
| status | Integer | - | 状態: 1=有効, 0=無効 |
| pageNum | Integer | - | ページ番号（デフォルト: 1） |
| pageSize | Integer | - | 1ページの件数（デフォルト: 10） |

**Response**: `Result<PageResponse<Department>>`

---

### 3.3 部門作成

```
POST /api/departments
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "deptCode": "DEPT-005",
  "deptName": "札幌支社",
  "region": "北海道",
  "parentId": null,
  "sortOrder": 5,
  "createBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| deptCode | String | ✅ | 部門コード（一意） |
| deptName | String | ✅ | 部門名 |
| region | String | - | 地域 |
| parentId | Long | - | 親部門ID |
| sortOrder | Integer | - | 表示順 |
| createBy | String | - | 作成者 |

**Response**: `Result<String>`

---

### 3.4 部門更新

```
PUT /api/departments/update
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "id": 1,
  "deptName": "東京本社（更新）",
  "region": "東京",
  "parentId": null,
  "sortOrder": 1,
  "status": 1,
  "version": 0,
  "updateBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 部門ID |
| deptName | String | - | 部門名 |
| region | String | - | 地域 |
| parentId | Long | - | 親部門ID |
| sortOrder | Integer | - | 表示順 |
| status | Integer | - | 状態 |
| version | Long | ✅ | 楽観ロック用バージョン |
| updateBy | String | - | 更新者 |

**Response**: `Result<String>`

---

### 3.5 部門削除

```
DELETE /api/departments/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 部門ID |

**Response**: `Result<String>`

---

## 4. 社員管理 API

### 4.1 社員検索（単一）

```
GET /api/employees/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 社員ID |

**Response**: `Result<Employee>`

---

### 4.2 社員一覧検索

```
GET /api/employees/list?empNo=&empName=&deptId=&empStatus=&pageNum=1&pageSize=10
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| empNo | String | - | 工番（部分一致） |
| empName | String | - | 社員名（部分一致） |
| deptId | Long | - | 部門ID |
| empStatus | Integer | - | 状態: 1=在職, 2=離職, 3=休職中 |
| pageNum | Integer | - | ページ番号（デフォルト: 1） |
| pageSize | Integer | - | 1ページの件数（デフォルト: 10） |

**Response**: `Result<PageResponse<Employee>>`

---

### 4.3 社員作成

```
POST /api/employees
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "empNo": "EMP-00003",
  "empName": "鈴木一郎",
  "gender": "MALE",
  "nationality": "日本",
  "deptId": 1,
  "hireDate": "2022-04-01",
  "phone": "090-9876-5432",
  "email": "ichiro.suzuki@example.com",
  "createBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| empNo | String | ✅ | 工番（一意） |
| empName | String | ✅ | 社員名 |
| gender | String | - | 性別: MALE / FEMALE |
| nationality | String | - | 国籍 |
| deptId | Long | - | 所属部門ID |
| hireDate | LocalDate | - | 入社日 |
| phone | String | - | 電話番号 |
| email | String | - | メール |
| createBy | String | - | 作成者 |

**Response**: `Result<String>`

---

### 4.4 社員更新

```
PUT /api/employees/update
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "id": 1,
  "empName": "山田太郎（更新）",
  "gender": "MALE",
  "deptId": 2,
  "phone": "090-1111-2222",
  "email": "taro.yamada@example.co.jp",
  "empStatus": 1,
  "version": 0,
  "updateBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 社員ID |
| empName | String | - | 社員名 |
| gender | String | - | 性別 |
| nationality | String | - | 国籍 |
| deptId | Long | - | 所属部門ID |
| phone | String | - | 電話番号 |
| email | String | - | メール |
| empStatus | Integer | - | 状態 |
| version | Long | ✅ | 楽観ロック用バージョン |
| updateBy | String | - | 更新者 |

**Response**: `Result<String>`

---

### 4.5 社員削除

```
DELETE /api/employees/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 社員ID |

**Response**: `Result<String>`

---

## 5. 寮管理 API

### 5.1 寮検索（単一）

```
GET /api/dormitories/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 寮ID |

**Response**: `Result<Dormitory>`

---

### 5.2 寮一覧検索

```
GET /api/dormitories/list?dormName=&region=&status=&pageNum=1&pageSize=10
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormName | String | - | 寮名（部分一致） |
| region | String | - | 地域（完全一致） |
| status | Integer | - | 状態: 1=運用中, 0=停止中 |
| pageNum | Integer | - | ページ番号（デフォルト: 1） |
| pageSize | Integer | - | 1ページの件数（デフォルト: 10） |

**Response**: `Result<PageResponse<Dormitory>>`

---

### 5.3 寮作成

```
POST /api/dormitories
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "dormName": "名古屋第一寮",
  "region": "名古屋",
  "address": "名古屋市中区...",
  "dormCondition": "ANY",
  "totalRooms": 30,
  "memo1": null,
  "memo2": null,
  "memo3": null,
  "createBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormName | String | ✅ | 寮名 |
| region | String | ✅ | 地域 |
| address | String | - | 住所 |
| dormCondition | String | - | 入居条件: MALE / FEMALE / ANY |
| totalRooms | Integer | - | 総部屋数 |
| memo1 | String | - | メモ1 |
| memo2 | String | - | メモ2 |
| memo3 | String | - | メモ3 |
| createBy | String | - | 作成者 |

**Response**: `Result<String>`

---

### 5.4 寮更新

```
PUT /api/dormitories/update
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "id": 1,
  "dormName": "東京第一寮（更新）",
  "region": "東京",
  "address": "東京都港区...",
  "dormCondition": "MALE",
  "totalRooms": 55,
  "memo1": null,
  "memo2": null,
  "memo3": null,
  "status": 1,
  "version": 0,
  "updateBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 寮ID |
| dormName | String | - | 寮名 |
| region | String | - | 地域 |
| address | String | - | 住所 |
| dormCondition | String | - | 入居条件 |
| totalRooms | Integer | - | 総部屋数 |
| memo1 | String | - | メモ1 |
| memo2 | String | - | メモ2 |
| memo3 | String | - | メモ3 |
| status | Integer | - | 状態 |
| version | Long | ✅ | 楽観ロック用バージョン |
| updateBy | String | - | 更新者 |

**Response**: `Result<String>`

---

### 5.5 寮削除

```
DELETE /api/dormitories/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 寮ID |

**Response**: `Result<String>`

---

## 6. 部屋管理 API

### 6.1 部屋検索（単一）

```
GET /api/rooms/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 部屋ID |

**Response**: `Result<Room>`

---

### 6.2 部屋一覧検索

```
GET /api/rooms/list?dormitoryId=&roomNumber=&status=&pageNum=1&pageSize=10
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormitoryId | Long | - | 寮ID |
| roomNumber | String | - | 部屋番号（部分一致） |
| status | Integer | - | 状態: 1=空室, 2=満室, 0=使用不可 |
| pageNum | Integer | - | ページ番号（デフォルト: 1） |
| pageSize | Integer | - | 1ページの件数（デフォルト: 10） |

**Response**: `Result<PageResponse<Room>>`

---

### 6.3 寮に属する部屋一覧

```
GET /api/rooms/by-dormitory/{dormitoryId}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormitoryId | Long | ✅ | 寮ID |

**Response**: `Result<List<Room>>`

---

### 6.4 部屋作成

```
POST /api/rooms
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "dormitoryId": 1,
  "roomNumber": "103",
  "capacity": 2,
  "dailyRate": 1500.00,
  "roomType": 0,
  "acType": 1,
  "memo1": "窓あり",
  "memo2": null,
  "memo3": null,
  "createBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormitoryId | Long | ✅ | 所属寮ID |
| roomNumber | String | ✅ | 部屋番号 |
| capacity | Integer | - | 定員（デフォルト: 1） |
| dailyRate | BigDecimal | - | 一日単価 |
| roomType | Integer | - | 室区分: 0=不明, 1=和室, 2=洋室 |
| acType | Integer | - | エアコン: 0=なし, 1=あり |
| memo1 | String | - | メモ1 |
| memo2 | String | - | メモ2 |
| memo3 | String | - | メモ3 |
| createBy | String | - | 作成者 |

**Response**: `Result<String>`

---

### 6.5 部屋更新

```
PUT /api/rooms/update
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "id": 1,
  "roomNumber": "101",
  "capacity": 2,
  "dailyRate": 1600.00,
  "roomType": 0,
  "acType": 1,
  "memo1": "南向き",
  "memo2": null,
  "memo3": null,
  "status": 1,
  "version": 0,
  "updateBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 部屋ID |
| roomNumber | String | - | 部屋番号 |
| capacity | Integer | - | 定員 |
| dailyRate | BigDecimal | - | 一日単価 |
| roomType | Integer | - | 室区分: 0=不明, 1=和室, 2=洋室 |
| acType | Integer | - | エアコン: 0=なし, 1=あり |
| memo1 | String | - | メモ1 |
| memo2 | String | - | メモ2 |
| memo3 | String | - | メモ3 |
| status | Integer | - | 状態 |
| version | Long | ✅ | 楽観ロック用バージョン |
| updateBy | String | - | 更新者 |

**Response**: `Result<String>`

---

### 6.6 部屋削除

```
DELETE /api/rooms/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 部屋ID |

**Response**: `Result<String>`

---

## 7. 入居履歴 API

### 7.1 入居履歴検索（単一）

```
GET /api/resident-records/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 入居履歴ID |

**Response**: `Result<ResidentRecord>`

---

### 7.2 入居履歴一覧検索

```
GET /api/resident-records/list?employeeId=&roomId=&isActive=&pageNum=1&pageSize=10
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| employeeId | Long | - | 社員ID |
| roomId | Long | - | 部屋ID |
| isActive | Integer | - | 入居状態: 1=入居中, 0=退寮済 |
| pageNum | Integer | - | ページ番号（デフォルト: 1） |
| pageSize | Integer | - | 1ページの件数（デフォルト: 10） |

**Response**: `Result<PageResponse<ResidentRecord>>`

---

### 7.3 入居登録（チェックイン）

```
POST /api/resident-records/checkin?employeeId=1&roomId=1&checkinDate=2026-06-01&plannedCheckoutDate=2026-06-30&notes=&createBy=admin
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| employeeId | Long | ✅ | 社員ID |
| roomId | Long | ✅ | 部屋ID |
| checkinDate | String | ✅ | 入寮日（yyyy-MM-dd） |
| plannedCheckoutDate | String | - | 退寮予定日（yyyy-MM-dd） |
| notes | String | - | 備考 |
| createBy | String | - | 作成者 |

**Response**: `Result<ResidentRecord>`

**業務ルール**:
- 同一社員の重複入居不可（既に入居中の場合エラー）
- 同一部屋の期間重複不可（`plannedCheckoutDate` を考慮してチェック）

---

### 7.4 退寮処理（チェックアウト）

```
PUT /api/resident-records/checkout/{id}?checkoutDate=2026-06-30&updateBy=admin
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id (Path) | Long | ✅ | 入居履歴ID |
| checkoutDate | String | - | 退寮日（省略時は当日、yyyy-MM-dd） |
| updateBy | String | - | 更新者 |

**Response**: `Result<ResidentRecord>`

**業務ルール**:
- 退寮日は入寮日より後である必要がある
- 既に退寮済みの場合はエラー
- 退寮時に **利用料金 = 日額 × 入居日数（入居日〜退寮日）** を自動計算し `totalFee` に設定

---

### 7.5 部屋移動

入居者を別の部屋に移動する。

```
POST /api/resident-records/transfer?currentRecordId=1&newRoomId=2&transferDate=2026-06-15&updateBy=admin
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| currentRecordId | Long | ✅ | 現在の入居履歴ID |
| newRoomId | Long | ✅ | 移動先部屋ID |
| transferDate | String | - | 移動日（yyyy-MM-dd、省略時は当日） |
| updateBy | String | - | 操作者ID |

**Response**: `Result<ResidentRecord>`

**業務ルール**:
- 移動先の部屋が満室の場合はエラー
- 移動元の入居履歴を退寮処理し、新しい入居履歴を作成する

---

### 7.6 入居履歴削除

```
DELETE /api/resident-records/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | 入居履歴ID |

**Response**: `Result<String>`

---

### 7.7 利用料金確認一覧

```
GET /api/resident-records/usage-fees
```

**認証**: 要 JWT

**Response**: `Result<List<ResidentRecord>>`

**算出ロジック**:
- **退寮済み**: DB保存済みの `totalFee`（退寮時に自動計算: 日額 × 入居日数）
- **入居中**: 日額 × 入居日数（入居日〜本日）を動的計算（DB未保存）

---

## 8. 責任者管理 API

### 8.1 責任者一覧取得

```
GET /api/managers/list?dormitoryId=&status=
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormitoryId | Long | - | 寮ID（絞り込み） |
| status | Integer | - | 状態: 1=在任中, 0=退任 |

**Response**: `Result<List<ManagerResponse>>`
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "dormitoryId": 1,
      "dormName": "東京第一寮",
      "employeeId": 1,
      "empName": "山田太郎",
      "empNo": "EMP-00001",
      "startDate": "2026-04-01",
      "endDate": null,
      "status": 1,
      "version": 0
    }
  ]
}
```

---

### 8.2 現任責任者取得

```
GET /api/managers/active?dormitoryId=1
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormitoryId | Long | ✅ | 寮ID |

**Response**: `Result<ManagerResponse>`

---

### 8.3 責任者設定・変更・解除

```
PUT /api/managers
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "id": null,
  "dormitoryId": 1,
  "employeeId": 1,
  "startDate": "2026-06-01",
  "endDate": null,
  "action": "SET",
  "version": null,
  "updateBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | 変更/解除時 | 責任者ID |
| dormitoryId | Long | 設定時 | 寮ID |
| employeeId | Long | 設定/変更時 | 社員ID |
| startDate | LocalDate | 設定時 | 開始日 |
| endDate | LocalDate | 解除時 | 終了日 |
| action | String | ✅ | SET=新規設定, CHANGE=変更, RELEASE=解除 |
| version | Long | 変更/解除時 | 楽観ロックバージョン |
| updateBy | String | - | 操作者ID |

**Response**: `Result<ManagerResponse>`

---

## 9. カレンダー表示 API

### 9.1 寮別入居カレンダー取得

指定された寮・年月の日別入居状況を取得する。

```
GET /api/calendar/occupancy?dormitoryId=1&year=2026&month=6
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormitoryId | Long | ✅ | 寮ID |
| year | int | ✅ | 対象年 |
| month | int | ✅ | 対象月 |

**Response**: `Result<CalendarOccupancyResponse>`

```json
{
  "code": 200,
  "data": {
    "year": 2026,
    "month": 6,
    "dormitoryId": 1,
    "dormitoryName": "東京第一寮",
    "rooms": [
      {
        "roomId": 1,
        "roomNumber": "101",
        "capacity": 2,
        "dailyRate": 1500.00,
        "roomStatus": 1,
        "days": { "1": "VACANT", "2": "OCCUPIED", "3": "CHECKIN" },
        "dailyOccupancy": { "1": 0, "2": 1, "3": 2 },
        "dailyOccupants": {
          "2": [{ "employeeId": 1, "empName": "山田太郎", "empNo": "EMP-00001", "active": true }]
        }
      }
    ]
  }
}
```

**days の値**:
| 値 | 説明 |
|----|------|
| `VACANT` | 空室 |
| `OCCUPIED` | 入居中 |
| `CHECKIN` | 入居日 |
| `CHECKOUT` | 退去日 |

---

## 10. 空室管理 API

### 10.1 空室一覧検索（ページング）

```
GET /api/vacancy/list?dormitoryId=&gender=&pageNum=1&pageSize=10
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormitoryId | Long | - | 寮ID（絞り込み） |
| gender | String | - | 性別条件: MALE / FEMALE / ANY |
| pageNum | Integer | - | ページ番号（デフォルト: 1） |
| pageSize | Integer | - | 1ページの件数（デフォルト: 10） |

**Response**: `Result<PageResponse<VacancyResponse>>`

---

### 10.2 全空室一覧取得（ページングなし）

```
GET /api/vacancy/all?dormitoryId=&gender=
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| dormitoryId | Long | - | 寮ID（絞り込み） |
| gender | String | - | 性別条件: MALE / FEMALE / ANY |

**Response**: `Result<List<VacancyResponse>>`

---

### 10.3 部屋入居可否判定

```
GET /api/vacancy/check?roomId=1
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| roomId | Long | ✅ | 部屋ID |

**Response**: `Result<Boolean>`（`true`=入居可, `false`=満室/使用不可）

---

## 11. 寮費計算 API

### 11.1 寮費計算

指定した年月の寮費を計算する。

```
POST /api/rents/calculate
```

**認証**: 要 JWT

**Request Body**:
```json
{
  "billingMonth": "2026-07",
  "dormitoryId": 1,
  "residentRecordId": null,
  "updateBy": "admin"
}
```

| フィールド | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| billingMonth | String | ✅ | 対象年月（yyyy-MM） |
| dormitoryId | Long | - | 寮ID（指定時は特定寮のみ計算） |
| residentRecordId | Long | - | 入居履歴ID（指定時は特定入居者のみ計算） |
| updateBy | String | - | 操作者ID |

**Response**: `Result<RentCalculateResponse>`

```json
{
  "code": 200,
  "data": {
    "billingMonth": "2026-07",
    "totalCount": 10,
    "successCount": 10,
    "errorCount": 0,
    "totalAmount": 465000.00,
    "items": [
      {
        "billingId": 1,
        "residentRecordId": 1,
        "empName": "山田太郎",
        "empNo": "EMP-00001",
        "dormName": "東京第一寮",
        "roomNumber": "101",
        "daysCount": 31,
        "dailyRate": 1500.00,
        "amount": 46500.00,
        "status": "計算完了",
        "message": null
      }
    ]
  }
}
```

---

### 11.2 寮費一覧取得

```
GET /api/rents/list?billingMonth=2026-07
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| billingMonth | String | ✅ | 対象年月（yyyy-MM） |

**Response**: `Result<RentCalculateResponse>`

---

### 11.3 請求データ削除

```
DELETE /api/rents/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id (Path) | Long | ✅ | 請求データID |

**Response**: `Result<String>`

---

## 12. 操作ログ API

### 12.1 操作ログ検索（単一）

```
GET /api/operation-logs/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id | Long | ✅ | ログID |

**Response**: `Result<OperationLog>`

---

### 12.2 操作ログ一覧検索

```
GET /api/operation-logs/list?operatorId=&operationType=&targetType=&resultStatus=&pageNum=1&pageSize=10
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| operatorId | String | - | 操作者ID（部分一致） |
| operationType | String | - | 操作タイプ |
| targetType | String | - | 対象種別 |
| resultStatus | Integer | - | 結果: 0=失敗, 1=成功 |
| pageNum | Integer | - | ページ番号（デフォルト: 1） |
| pageSize | Integer | - | 1ページの件数（デフォルト: 10） |

**Response**: `Result<PageResponse<OperationLog>>`

---

### 12.3 操作ログ登録

```
POST /api/operation-logs
```

**認証**: 要 JWT

**Request Body**: `OperationLog` エンティティ

**Response**: `Result<Void>`

---

## 13. Excel インポート / CSV エクスポート API

### 13.1 Excel ファイルアップロード・インポート

```
POST /api/import/upload?importType=DORMITORY&createBy=admin
```

**認証**: 要 JWT

**Content-Type**: `multipart/form-data`

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| file | File | ✅ | アップロードするExcelファイル（.xlsx/.xls） |
| importType | String | ✅ | インポート種別: DORMITORY / ROOM / EMPLOYEE / RESIDENT / BILLING |
| createBy | String | - | 操作者ID（デフォルト: system） |

**Response**: `Result<ImportResultResponse>`

```json
{
  "code": 200,
  "message": "インポート処理完了",
  "data": {
    "importLogId": 1,
    "fileName": "寮マスタ.xlsx",
    "importType": "DORMITORY",
    "totalCount": 10,
    "successCount": 10,
    "errorCount": 0,
    "errorMessages": [],
    "importStatus": 1
  }
}
```

**importStatus**: 1=成功, 2=一部失敗, 3=失敗

---

### 13.2 インポート履歴検索（単一）

```
GET /api/import/{id}
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| id (Path) | Long | ✅ | インポートログID |

**Response**: `Result<ImportLog>`

---

### 13.3 インポート履歴一覧検索

```
GET /api/import/list?importType=&importStatus=&pageNum=1&pageSize=10
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| importType | String | - | インポート種別で絞り込み |
| importStatus | Integer | - | 状態: 0=処理中, 1=成功, 2=一部失敗, 3=失敗 |
| pageNum | Integer | - | ページ番号（デフォルト: 1） |
| pageSize | Integer | - | 1ページの件数（デフォルト: 10） |

**Response**: `Result<PageResponse<ImportLog>>`

---

### 13.4 CSV エクスポート

```
GET /api/import/export?exportType=RESIDENT&billingMonth=2026-07&dormitoryId=1&region=
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| exportType | String | ✅ | 出力種別: RESIDENT / BILLING / VACANCY |
| billingMonth | String | - | 対象年月（yyyy-MM） |
| dormitoryId | Long | - | 寮ID（絞り込み） |
| region | String | - | 地域（絞り込み） |

**Response**: `Result<ExportResultResponse>`

```json
{
  "code": 200,
  "data": {
    "rows": [["ヘッダー1", "ヘッダー2"], ["データ1", "データ2"]],
    "exportType": "RESIDENT",
    "totalCount": 100,
    "fileName": "resident_2026-07.csv",
    "headers": ["列1", "列2"]
  }
}
```

---

## 14. 帳票・統計 API

### 14.1 ダッシュボードサマリー

システム全体のサマリー情報を取得する。

```
GET /api/reports/summary
```

**認証**: 要 JWT

**Response**: `Result<SummaryReportResponse>`

```json
{
  "code": 200,
  "data": {
    "totalDormitories": 5,
    "totalRooms": 20,
    "vacantRooms": 8,
    "currentResidents": 10,
    "totalResidentRecords": 13,
    "employeesWithoutResident": 2
  }
}
```

---

### 14.2 寮別稼働率レポート

寮ごとの部屋稼働率を取得する。

```
GET /api/reports/occupancy?region=
```

**認証**: 要 JWT

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| region | String | - | 地域で絞り込み（省略時は全地域） |

**Response**: `Result<List<OccupancyReportResponse>>`

```json
{
  "code": 200,
  "data": [
    {
      "dormitoryId": 1,
      "dormName": "東京第一寮",
      "region": "東京",
      "totalRooms": 6,
      "occupiedRooms": 3,
      "vacantRooms": 3,
      "totalCapacity": 12,
      "totalOccupancy": 5,
      "occupancyRate": 50.0
    }
  ]
}
```

---

## 15. 開発用 API（dev/qa 環境のみ）

> **注意**: これらのAPIは `@Profile({"dev", "qa"})` により本番環境では無効化されています。

### 15.1 認証テスト

```
GET /api/test/auth
```

**認証**: 不要

現在の認証状態を確認する。

**Response (認証済み)**:
```
Login User : admin
```

**Response (未認証)**:
```
User is not authenticated
```

---

### 15.2 JWT トークン発行

```
GET /test/token?userId=admin
```

**認証**: 不要

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| userId | String | - | ユーザーID（デフォルト: admin） |

**Response**:
```json
{
  "code": 200,
  "message": "JWT token generated for userId: admin",
  "data": "eyJhbGciOiJIUzI1NiJ9..."
}
```

---

### 15.3 テーブルカラム一覧（デバッグ用）

```
GET /test/columns?tableName=tbl_user
```

**認証**: 不要

| パラメータ | 型 | 必須 | 説明 |
|-----------|-----|------|------|
| tableName | String | ✅ | テーブル名 |

**Response**: `Result<List<Map<String, Object>>>`

---

## エラーレスポンス例

### 401 未認証
```json
{
  "code": 401,
  "message": "未ログインまたはトークン期限切れ"
}
```

### 403 権限なし
```json
{
  "code": 403,
  "message": "権限がありません"
}
```

### 409 楽観ロック競合
```json
{
  "code": 400,
  "message": "同時更新による競合が発生しました。再試行してください。"
}
```

### 500 サーバーエラー
```json
{
  "code": 500,
  "message": "サーバー内部エラーが発生しました"
}
```

---

## エンティティフィールド一覧

### User
| フィールド | 型 | 説明 |
|-----------|-----|------|
| userid | String | ユーザーID（PK） |
| password | String | パスワード |
| userName | String | ユーザー名 |
| enabled | Boolean | 有効フラグ |
| createBy | String | 作成者 |
| createTime | LocalDateTime | 作成日時 |
| updateBy | String | 更新者 |
| updateTime | LocalDateTime | 更新日時 |

### Department
| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | 部門ID（PK） |
| deptCode | String | 部門コード（UK） |
| deptName | String | 部門名 |
| region | String | 地域 |
| parentId | Long | 親部門ID |
| sortOrder | Integer | 表示順 |
| status | Integer | 状態: 1=有効, 0=無効 |
| version | Long | 楽観ロックバージョン |
| createBy / createTime / updateBy / updateTime | - | 監査フィールド |

### Employee
| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | 社員ID（PK） |
| empNo | String | 工番（UK） |
| empName | String | 社員名 |
| gender | String | 性別: MALE / FEMALE |
| nationality | String | 国籍 |
| deptId | Long | 所属部門ID |
| deptName | String | 部門名（JOIN） |
| firstUseDate | LocalDate | 初回入寮日 |
| phone | String | 電話番号 |
| email | String | メール |
| hireDate | LocalDate | 入社日 |
| resignDate | LocalDate | 退職日 |
| empStatus | Integer | 状態: 1=在職, 2=離職, 3=休職中 |
| version | Long | 楽観ロックバージョン |
| createBy / createTime / updateBy / updateTime | - | 監査フィールド |

### Dormitory
| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | 寮ID（PK） |
| dormName | String | 寮名 |
| region | String | 地域 |
| address | String | 住所 |
| dormCondition | String | 入居条件: MALE / FEMALE / ANY |
| totalRooms | Integer | 総部屋数 |
| memo1 | String | メモ1 |
| memo2 | String | メモ2 |
| memo3 | String | メモ3 |
| status | Integer | 状態: 1=運用中, 0=停止中 |
| version | Long | 楽観ロックバージョン |
| createBy / createTime / updateBy / updateTime | - | 監査フィールド |

### Room
| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | 部屋ID（PK） |
| dormitoryId | Long | 所属寮ID |
| roomNumber | String | 部屋番号 |
| capacity | Integer | 定員 |
| currentOccupancy | Integer | 現在入居者数 |
| dailyRate | BigDecimal | 一日単価 |
| roomType | Integer | 室区分: 0=不明, 1=和室, 2=洋室 |
| acType | Integer | エアコン: 0=なし, 1=あり |
| memo1 | String | メモ1 |
| memo2 | String | メモ2 |
| memo3 | String | メモ3 |
| status | Integer | 状態: 1=空室, 2=満室, 0=使用不可 |
| version | Long | 楽観ロックバージョン |
| dormName | String | 寮名（JOIN） |
| dormCondition | String | 入居条件（JOIN） |
| region | String | 地域（JOIN） |
| createBy / createTime / updateBy / updateTime | - | 監査フィールド |

### ResidentRecord
| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | 入居履歴ID（PK） |
| employeeId | Long | 社員ID |
| roomId | Long | 部屋ID |
| checkinDate | LocalDate | 入寮日 |
| plannedCheckoutDate | LocalDate | 退寮予定日 |
| checkoutDate | LocalDate | 退寮日（NULL=入居中） |
| isActive | Integer | 入居状態: 1=入居中, 0=退寮済 |
| notes | String | 備考 |
| totalFee | BigDecimal | 利用料金合計（退寮時に計算・設定） |
| status | String | 状態 |
| version | Long | 楽観ロックバージョン |
| roomNumber | String | 部屋番号（JOIN） |
| dormitoryId | Long | 寮ID（JOIN） |
| dormName | String | 寮名（JOIN） |
| dailyRate | BigDecimal | 日額（JOIN） |
| empName | String | 社員名（JOIN） |
| empNo | String | 工番（JOIN） |
| createBy / createTime / updateBy / updateTime | - | 監査フィールド |

### DormManager（責任者）
| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | 責任者ID（PK） |
| dormitoryId | Long | 寮ID |
| employeeId | Long | 社員ID |
| startDate | LocalDate | 開始日 |
| endDate | LocalDate | 終了日（NULL=在任中） |
| status | Integer | 状態: 1=在任中, 0=退任 |
| version | Long | 楽観ロックバージョン |
| dormName | String | 寮名（JOIN） |
| empName | String | 社員名（JOIN） |
| empNo | String | 工番（JOIN） |
| createBy / createTime / updateBy / updateTime | - | 監査フィールド |

### Billing（寮費請求）
| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | 請求ID（PK） |
| residentRecordId | Long | 入居履歴ID |
| billingMonth | String | 請求年月（yyyy-MM） |
| daysCount | Integer | 日数 |
| dailyRate | BigDecimal | 日額 |
| amount | BigDecimal | 請求金額 |
| status | Integer | 状態 |
| notes | String | 備考 |
| version | Long | 楽観ロックバージョン |
| empName | String | 社員名（JOIN） |
| empNo | String | 工番（JOIN） |
| roomNumber | String | 部屋番号（JOIN） |
| dormName | String | 寮名（JOIN） |
| createBy / createTime / updateBy / updateTime | - | 監査フィールド |

### OperationLog
| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | ログID（PK） |
| operatorId | String | 操作者ID |
| operationType | String | 操作タイプ |
| targetType | String | 対象種別 |
| targetId | String | 対象ID |
| description | String | 操作説明 |
| clientIp | String | クライアントIP |
| traceId | String | トレースID |
| requestUrl | String | リクエストURL |
| httpMethod | String | HTTPメソッド |
| requestParams | String | リクエストパラメータ |
| beforeJson | String | 変更前JSON |
| afterJson | String | 変更後JSON |
| resultStatus | Integer | 結果: 0=失敗, 1=成功 |
| version | Long | 楽観ロックバージョン |
| createBy / createTime / updateBy / updateTime | - | 監査フィールド |

### ImportLog
| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | ログID（PK） |
| fileName | String | ファイル名 |
| importType | String | インポート種別 |
| totalCount | Integer | 総件数 |
| successCount | Integer | 成功件数 |
| errorCount | Integer | エラー件数 |
| errorDetails | String | エラー詳細 |
| importStatus | Integer | 状態: 0=処理中, 1=成功, 2=一部失敗, 3=失敗 |
| operatorId | String | 操作者ID |
| version | Long | 楽観ロックバージョン |
| createBy / createTime / updateBy / updateTime | - | 監査フィールド |
