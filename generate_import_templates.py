"""
Excelインポート用テンプレートファイル & サンプルデータ生成スクリプト
CNC-DMS 寮管理システム

生成ファイル:
  テンプレート:
    - DORMITORY_template.xlsx   (寮マスタ)
    - ROOM_template.xlsx        (部屋マスタ)
    - EMPLOYEE_template.xlsx    (社員マスタ)
    - RESIDENT_template.xlsx    (入退寮履歴)
    - BILLING_template.xlsx     (寮費請求)
  サンプルデータ:
    - DORMITORY_sample.xlsx
    - ROOM_sample.xlsx
    - EMPLOYEE_sample.xlsx
    - RESIDENT_sample.xlsx
"""

import openpyxl
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side, numbers
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.datavalidation import DataValidation
from datetime import date, datetime
import os

OUTPUT_DIR = r"C:\Users\Administrator\IdeaProjects\CNC-DMS\DOC"

# ============================================================
# 共通スタイル定義
# ============================================================
HEADER_FONT = Font(name="Yu Gothic", size=11, bold=True, color="FFFFFF")
HEADER_FILL = PatternFill(start_color="4472C4", end_color="4472C4", fill_type="solid")
HEADER_ALIGNMENT = Alignment(horizontal="center", vertical="center", wrap_text=True)

DATA_FONT = Font(name="Yu Gothic", size=10)
DATA_ALIGNMENT = Alignment(vertical="center")

THIN_BORDER = Border(
    left=Side(style="thin"),
    right=Side(style="thin"),
    top=Side(style="thin"),
    bottom=Side(style="thin"),
)

REQUIRED_FILL = PatternFill(start_color="FFF2CC", end_color="FFF2CC", fill_type="solid")

# 列幅の目安
COL_WIDTHS = {
    "id": 8, "name": 20, "number": 14, "date": 14,
    "condition": 12, "count": 10, "rate": 12, "address": 30,
    "phone": 16, "email": 26, "notes": 30, "memo": 26,
    "gender": 8, "nationality": 12, "region": 14,
}


def apply_header_style(ws, headers, row=1):
    """ヘッダー行にスタイルを適用"""
    for col_idx, header in enumerate(headers, 1):
        cell = ws.cell(row=row, column=col_idx, value=header)
        cell.font = HEADER_FONT
        cell.fill = HEADER_FILL
        cell.alignment = HEADER_ALIGNMENT
        cell.border = THIN_BORDER


def apply_data_style(ws, start_row, end_row, num_cols):
    """データ行にスタイルを適用"""
    for r in range(start_row, end_row + 1):
        for c in range(1, num_cols + 1):
            cell = ws.cell(row=r, column=c)
            cell.font = DATA_FONT
            cell.alignment = DATA_ALIGNMENT
            cell.border = THIN_BORDER


def set_column_widths(ws, widths):
    """列幅を設定"""
    for col_idx, w in enumerate(widths, 1):
        ws.column_dimensions[get_column_letter(col_idx)].width = w


def mark_required_columns(ws, header_row, num_cols, required_indices):
    """必須列のヘッダーに色付け（薄黄色）"""
    for idx in required_indices:
        cell = ws.cell(row=header_row, column=idx + 1)
        cell.fill = PatternFill(start_color="F4B183", end_color="F4B183", fill_type="solid")


def add_instruction_row(ws, row, num_cols, text, color="D9E2F3"):
    """説明行を追加"""
    fill = PatternFill(start_color=color, end_color=color, fill_type="solid")
    ws.merge_cells(start_row=row, start_column=1, end_row=row, end_column=num_cols)
    cell = ws.cell(row=row, column=1, value=text)
    cell.font = Font(name="Yu Gothic", size=9, italic=True, color="333333")
    cell.fill = fill
    cell.alignment = Alignment(vertical="center")


# ============================================================
# 1. 寮マスタ (DORMITORY) テンプレート
# ============================================================
def create_dormitory_template():
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "寮マスタ"

    headers = ["寮名称*", "地域*", "住所", "入居条件", "総部屋数"]
    required = [0, 1]  # 寮名称, 地域 は必須

    apply_header_style(ws, headers)
    mark_required_columns(ws, 1, len(headers), required)
    set_column_widths(ws, [22, 16, 32, 14, 12])

    add_instruction_row(ws, 2, len(headers),
        "【記入要領】 *マークは必須項目です。入居条件: MALE(男性のみ)/FEMALE(女性のみ)/ANY(男女混在可)。総部屋数は整数で入力。")
    ws.row_dimensions[2].height = 22

    # 入力規則
    dv_condition = DataValidation(type="list", formula1='"MALE,FEMALE,ANY"', allow_blank=True)
    dv_condition.error = "MALE, FEMALE, ANY のいずれかを選択してください"
    ws.add_data_validation(dv_condition)
    dv_condition.add(f"D3:D102")

    # シート保護（ヘッダーのみ保護）
    ws.freeze_panes = "A2"

    filepath = os.path.join(OUTPUT_DIR, "DORMITORY_template.xlsx")
    wb.save(filepath)
    print(f"Created: {filepath}")
    return filepath


# ============================================================
# 2. 部屋マスタ (ROOM) テンプレート
# ============================================================
def create_room_template():
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "部屋マスタ"

    headers = ["寮ID*", "部屋番号*", "定員", "日額寮費"]
    required = [0, 1]

    apply_header_style(ws, headers)
    mark_required_columns(ws, 1, len(headers), required)
    set_column_widths(ws, [10, 14, 8, 12])

    add_instruction_row(ws, 2, len(headers),
        "【記入要領】 *マークは必須項目です。寮IDは tbl_dormitory.id を数値で入力。定員は整数(デフォルト1)。日額寮費は数値(例:1500.00)。")

    ws.freeze_panes = "A2"

    filepath = os.path.join(OUTPUT_DIR, "ROOM_template.xlsx")
    wb.save(filepath)
    print(f"Created: {filepath}")
    return filepath


# ============================================================
# 3. 社員マスタ (EMPLOYEE) テンプレート
# ============================================================
def create_employee_template():
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "社員マスタ"

    headers = ["社員番号*", "氏名*", "所属部門コード*", "性別", "国籍", "入社日*", "電話番号", "メールアドレス"]
    required = [0, 1, 2, 5]  # 社員番号, 氏名, 所属部門コード, 入社日 は必須

    apply_header_style(ws, headers)
    mark_required_columns(ws, 1, len(headers), required)
    set_column_widths(ws, [14, 20, 18, 8, 12, 14, 16, 28])

    add_instruction_row(ws, 2, len(headers),
        "【記入要領】 *マークは必須項目です。所属部門コードは tbl_department.dept_code を入力（例:DEPT-001）。性別: MALE/FEMALE。国籍: 日本/中国/その他。入社日は YYYY/MM/DD 形式。電話・メールは任意。")

    dv_gender = DataValidation(type="list", formula1='"MALE,FEMALE"', allow_blank=True)
    dv_gender.error = "MALE または FEMALE を選択してください"
    ws.add_data_validation(dv_gender)
    dv_gender.add("D3:D102")

    ws.freeze_panes = "A2"

    filepath = os.path.join(OUTPUT_DIR, "EMPLOYEE_template.xlsx")
    wb.save(filepath)
    print(f"Created: {filepath}")
    return filepath


# ============================================================
# 4. 入退寮履歴 (RESIDENT) テンプレート
# ============================================================
def create_resident_template():
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "入退寮履歴"

    headers = ["社員ID*", "部屋ID*", "入寮日*", "退寮日", "備考"]
    required = [0, 1, 2]

    apply_header_style(ws, headers)
    mark_required_columns(ws, 1, len(headers), required)
    set_column_widths(ws, [10, 10, 14, 14, 32])

    add_instruction_row(ws, 2, len(headers),
        "【記入要領】 *マークは必須項目です。社員IDは tbl_employee.id、部屋IDは tbl_room.id を数値で入力。日付は YYYY/MM/DD 形式。退寮日が空の場合は入居中扱い。")

    ws.freeze_panes = "A2"

    filepath = os.path.join(OUTPUT_DIR, "RESIDENT_template.xlsx")
    wb.save(filepath)
    print(f"Created: {filepath}")
    return filepath


# ============================================================
# 5. 寮費請求 (BILLING) テンプレート
# ============================================================
def create_billing_template():
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "寮費請求"

    headers = ["入居履歴ID*", "請求年月*", "請求金額*", "支払期限", "備考"]
    required = [0, 1, 2]

    apply_header_style(ws, headers)
    mark_required_columns(ws, 1, len(headers), required)
    set_column_widths(ws, [12, 14, 14, 14, 32])

    add_instruction_row(ws, 2, len(headers),
        "【記入要領】 *マークは必須項目です。請求年月は YYYY-MM 形式。請求金額は数値(例:45000)。支払期限は YYYY/MM/DD 形式。")

    ws.freeze_panes = "A2"

    filepath = os.path.join(OUTPUT_DIR, "BILLING_template.xlsx")
    wb.save(filepath)
    print(f"Created: {filepath}")
    return filepath


# ============================================================
# サンプルデータ生成
# ============================================================

def create_dormitory_sample():
    """寮マスタ サンプルデータ"""
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "寮マスタ"

    headers = ["寮名称", "地域", "住所", "入居条件", "総部屋数"]
    apply_header_style(ws, headers)
    set_column_widths(ws, [22, 16, 32, 14, 12])

    data = [
        ["第1寮 (本社前)",  "東京都大田区", "東京都大田区南蒲田1-2-3", "MALE", 24],
        ["第2寮 (羽田)",    "東京都大田区", "東京都大田区羽田4-5-6",  "MALE", 18],
        ["第3寮 (川崎)",    "神奈川県川崎市", "神奈川県川崎市川崎区7-8-9", "ANY", 30],
        ["女性寮 (品川)",   "東京都品川区", "東京都品川区南品川2-3-4", "FEMALE", 16],
        ["中国出張者寮A",   "埼玉県さいたま市", "埼玉県さいたま市大宮区5-6-7", "ANY", 20],
    ]

    for r, row_data in enumerate(data, 2):
        for c, val in enumerate(row_data, 1):
            ws.cell(row=r, column=c, value=val)

    apply_data_style(ws, 2, len(data) + 1, len(headers))
    ws.freeze_panes = "A2"

    filepath = os.path.join(OUTPUT_DIR, "DORMITORY_sample.xlsx")
    wb.save(filepath)
    print(f"Created: {filepath}")
    return filepath


def create_room_sample():
    """部屋マスタ サンプルデータ（寮ID=1〜5に対応）"""
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "部屋マスタ"

    headers = ["寮ID", "部屋番号", "定員", "日額寮費"]
    apply_header_style(ws, headers)
    set_column_widths(ws, [10, 14, 8, 12])

    data = [
        # 第1寮 (ID=1) - 24室
        [1, "101", 1, 1500], [1, "102", 1, 1500], [1, "103", 1, 1500],
        [1, "104", 1, 1500], [1, "105", 1, 1500], [1, "106", 1, 1500],
        [1, "201", 1, 1600], [1, "202", 1, 1600], [1, "203", 1, 1600],
        [1, "204", 1, 1600], [1, "205", 1, 1600], [1, "206", 1, 1600],
        [1, "301", 1, 1700], [1, "302", 1, 1700], [1, "303", 1, 1700],
        [1, "304", 1, 1700], [1, "305", 1, 1700], [1, "306", 1, 1700],
        # 第2寮 (ID=2) - 18室
        [2, "101", 1, 1400], [2, "102", 1, 1400], [2, "103", 1, 1400],
        [2, "104", 1, 1400], [2, "105", 1, 1400], [2, "106", 1, 1400],
        [2, "201", 1, 1500], [2, "202", 1, 1500], [2, "203", 1, 1500],
        [2, "204", 1, 1500], [2, "205", 1, 1500], [2, "206", 1, 1500],
        # 第3寮 (ID=3) - 30室 (一部抜粋)
        [3, "101", 2, 1200], [3, "102", 2, 1200], [3, "103", 2, 1200],
        [3, "104", 2, 1200], [3, "105", 1, 1300], [3, "106", 1, 1300],
        [3, "201", 1, 1400], [3, "202", 1, 1400], [3, "203", 1, 1400],
        # 女性寮 (ID=4) - 16室
        [4, "101", 1, 1600], [4, "102", 1, 1600], [4, "103", 1, 1600],
        [4, "104", 1, 1600], [4, "201", 1, 1700], [4, "202", 1, 1700],
        # 中国出張者寮A (ID=5) - 20室 (一部)
        [5, "101", 1, 1300], [5, "102", 1, 1300], [5, "103", 1, 1300],
        [5, "104", 1, 1300], [5, "201", 1, 1400], [5, "202", 1, 1400],
    ]

    for r, row_data in enumerate(data, 2):
        for c, val in enumerate(row_data, 1):
            cell = ws.cell(row=r, column=c, value=val)
            if c == 4:  # 日額寮費: 数値形式
                cell.number_format = '#,##0'

    apply_data_style(ws, 2, len(data) + 1, len(headers))
    ws.freeze_panes = "A2"

    filepath = os.path.join(OUTPUT_DIR, "ROOM_sample.xlsx")
    wb.save(filepath)
    print(f"Created: {filepath}")
    return filepath


def create_employee_sample():
    """社員マスタ サンプルデータ"""
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "社員マスタ"

    headers = ["社員番号", "氏名", "所属部門コード", "性別", "国籍", "入社日", "電話番号", "メールアドレス"]
    apply_header_style(ws, headers)
    set_column_widths(ws, [14, 20, 18, 8, 12, 14, 16, 28])

    # 部門コード: DEPT-001=東京本社, DEPT-002=大阪支社, DEPT-003=名古屋支社,
    #             DEPT-004=福岡支社, DEPT-005=札幌営業所, DEPT-102=東京本社 開発部, DEPT-201=大阪支社 営業部
    data = [
        # 日本社員
        ["CNC-0001", "田中 太郎",    "DEPT-102", "MALE",   "日本", date(2020, 4, 1),  "090-1111-2222", "tanaka.taro@cnc-dms.example.com"],
        ["CNC-0002", "佐藤 花子",    "DEPT-001", "FEMALE", "日本", date(2021, 4, 1),  "090-2222-3333", "sato.hanako@cnc-dms.example.com"],
        ["CNC-0003", "鈴木 一郎",    "DEPT-102", "MALE",   "日本", date(2019, 4, 1),  "090-3333-4444", "suzuki.ichiro@cnc-dms.example.com"],
        ["CNC-0004", "高橋 次郎",    "DEPT-002", "MALE",   "日本", date(2020, 4, 1),  "090-4444-5555", "takahashi.jiro@cnc-dms.example.com"],
        ["CNC-0005", "伊藤 三郎",    "DEPT-003", "MALE",   "日本", date(2018, 4, 1),  "090-5555-6666", "ito.saburo@cnc-dms.example.com"],
        ["CNC-0006", "渡辺 美咲",    "DEPT-201", "FEMALE", "日本", date(2022, 4, 1),  "090-6666-7777", "watanabe.misaki@cnc-dms.example.com"],
        ["CNC-0007", "山本 健太",    "DEPT-102", "MALE",   "日本", date(2021, 4, 1),  "090-7777-8888", "yamamoto.kenta@cnc-dms.example.com"],
        ["CNC-0008", "中村 優子",    "DEPT-001", "FEMALE", "日本", date(2023, 4, 1),  "090-8888-9999", "nakamura.yuko@cnc-dms.example.com"],
        ["CNC-0009", "小林 大輔",    "DEPT-004", "MALE",   "日本", date(2019, 4, 1),  "090-9999-0000", "kobayashi.daisuke@cnc-dms.example.com"],
        ["CNC-0010", "加藤 恵美",    "DEPT-005", "FEMALE", "日本", date(2022, 4, 1),  "090-1010-2020", "kato.emi@cnc-dms.example.com"],
        # 中国出張社員
        ["CNC-C001", "張 偉",       "DEPT-102", "MALE",   "中国", date(2023, 6, 1),  "080-1111-2222", "zhang.wei@cnc-dms.example.com"],
        ["CNC-C002", "李 娜",       "DEPT-003", "FEMALE", "中国", date(2023, 6, 1),  "080-2222-3333", "li.na@cnc-dms.example.com"],
        ["CNC-C003", "王 強",       "DEPT-002", "MALE",   "中国", date(2023, 7, 1),  "080-3333-4444", "wang.qiang@cnc-dms.example.com"],
        ["CNC-C004", "趙 麗",       "DEPT-201", "FEMALE", "中国", date(2024, 1, 15), "080-4444-5555", "zhao.li@cnc-dms.example.com"],
        ["CNC-C005", "劉 洋",       "DEPT-102", "MALE",   "中国", date(2024, 1, 15), "080-5555-6666", "liu.yang@cnc-dms.example.com"],
        ["CNC-C006", "陳 静",       "DEPT-001", "FEMALE", "中国", date(2024, 3, 1),  "080-6666-7777", "chen.jing@cnc-dms.example.com"],
        ["CNC-C007", "楊 明",       "DEPT-004", "MALE",   "中国", date(2024, 3, 1),  "080-7777-8888", "yang.ming@cnc-dms.example.com"],
        ["CNC-C008", "黄 芳",       "DEPT-005", "FEMALE", "中国", date(2024, 4, 1),  "080-8888-9999", "huang.fang@cnc-dms.example.com"],
    ]

    for r, row_data in enumerate(data, 2):
        for c, val in enumerate(row_data, 1):
            cell = ws.cell(row=r, column=c, value=val)
            if c == 6 and val is not None:  # 入社日: 日付形式
                cell.number_format = 'YYYY/MM/DD'

    apply_data_style(ws, 2, len(data) + 1, len(headers))
    ws.freeze_panes = "A2"

    filepath = os.path.join(OUTPUT_DIR, "EMPLOYEE_sample.xlsx")
    wb.save(filepath)
    print(f"Created: {filepath}")
    return filepath


def create_resident_sample():
    """入退寮履歴 サンプルデータ"""
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "入退寮履歴"

    headers = ["社員ID", "部屋ID", "入寮日", "退寮日", "備考"]
    apply_header_style(ws, headers)
    set_column_widths(ws, [10, 10, 14, 14, 32])

    data = [
        # 社員ID=1〜10 (日本社員), 部屋ID=1〜 (各部屋)
        # 入居中 (退寮日 NULL)
        [1,  1,  date(2025, 4, 1),  None, "新入社員入寮"],
        [2,  31, date(2025, 4, 1),  None, "新入社員入寮 (女性寮)"],
        [3,  2,  date(2025, 4, 1),  None, "新入社員入寮"],
        [4,  3,  date(2025, 4, 1),  None, "新入社員入寮"],
        [5,  4,  date(2025, 4, 1),  None, "新入社員入寮"],
        [6,  32, date(2025, 4, 1),  None, "新入社員入寮 (女性寮)"],
        [7,  5,  date(2025, 4, 1),  None, "新入社員入寮"],
        # 中国出張社員入寮
        [11, 37, date(2025, 6, 1),  None, "中国出張者 第3寮"],
        [12, 38, date(2025, 6, 1),  None, "中国出張者 第3寮"],
        [13, 39, date(2025, 6, 1),  None, "中国出張者 第3寮"],
        [14, 40, date(2025, 6, 1),  None, "中国出張者 第3寮"],
        [15, 43, date(2025, 7, 1),  None, "中国出張者 中国出張者寮A"],
        [16, 44, date(2025, 7, 1),  None, "中国出張者 中国出張者寮A"],
        [17, 45, date(2025, 7, 1),  None, "中国出張者 中国出張者寮A"],
        [18, 46, date(2025, 7, 1),  None, "中国出張者 中国出張者寮A"],
        # 退寮済
        [8,  33, date(2024, 10, 1), date(2025, 3, 31), "退職"],
        [9,  6,  date(2024, 10, 1), date(2025, 3, 31), "転勤"],
        [10, 34, date(2024, 10, 1), date(2025, 3, 31), "退職 (女性寮)"],
    ]

    for r, row_data in enumerate(data, 2):
        for c, val in enumerate(row_data, 1):
            cell = ws.cell(row=r, column=c, value=val)
            if c in (3, 4) and val is not None:
                cell.number_format = 'YYYY/MM/DD'

    apply_data_style(ws, 2, len(data) + 1, len(headers))
    ws.freeze_panes = "A2"

    filepath = os.path.join(OUTPUT_DIR, "RESIDENT_sample.xlsx")
    wb.save(filepath)
    print(f"Created: {filepath}")
    return filepath


# ============================================================
# メイン
# ============================================================
if __name__ == "__main__":
    os.makedirs(OUTPUT_DIR, exist_ok=True)

    print("=" * 60)
    print("テンプレートファイル生成")
    print("=" * 60)
    create_dormitory_template()
    create_room_template()
    create_employee_template()
    create_resident_template()
    create_billing_template()

    print()
    print("=" * 60)
    print("サンプルデータファイル生成")
    print("=" * 60)
    create_dormitory_sample()
    create_room_sample()
    create_employee_sample()
    create_resident_sample()

    print()
    print("=" * 60)
    print("全ファイル生成完了")
    print(f"出力先: {OUTPUT_DIR}")
    print("=" * 60)
