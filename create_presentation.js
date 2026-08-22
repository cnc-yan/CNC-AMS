const pptxgen = require("pptxgenjs");

const pres = new pptxgen();
pres.layout = "LAYOUT_16x9";
pres.author = "CNC-DMS Team";
pres.title = "CNC寮管理システム 機能概要";

// ============================================================
// COLOR PALETTE: Midnight Executive
// ============================================================
const C = {
  navy: "1E2761",
  navyDark: "151D4A",
  iceBlue: "CADCFC",
  iceBlueLight: "E8F0FE",
  white: "FFFFFF",
  textDark: "1E293B",
  textMuted: "64748B",
  textLight: "94A3B8",
  teal: "0D9488",
  tealLight: "CCFBF1",
  coral: "F97316",
  coralLight: "FFF7ED",
  green: "16A34A",
  greenLight: "F0FDF4",
  red: "DC2626",
  redLight: "FEF2F2",
  bgLight: "F8FAFC",
  border: "E2E8F0",
};

// ============================================================
// HELPER: Fresh shadow factory (avoid mutation issues)
// ============================================================
const cardShadow = () => ({ type: "outer", color: "000000", blur: 6, offset: 2, angle: 135, opacity: 0.10 });
const lightShadow = () => ({ type: "outer", color: "000000", blur: 4, offset: 1, angle: 135, opacity: 0.08 });

// ============================================================
// HELPER: Add dark slide background with subtle gradient effect
// ============================================================
function addDarkBg(slide) {
  slide.background = { color: C.navy };
  // Decorative circle top-right
  slide.addShape(pres.shapes.OVAL, {
    x: 7.5, y: -1.5, w: 5, h: 5,
    fill: { color: C.navyDark, transparency: 30 },
  });
  // Decorative circle bottom-left
  slide.addShape(pres.shapes.OVAL, {
    x: -2, y: 3.5, w: 4.5, h: 4.5,
    fill: { color: C.navyDark, transparency: 40 },
  });
}

// ============================================================
// HELPER: Add light slide header bar
// ============================================================
function addLightHeader(slide, title) {
  // Top accent bar
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 0.06,
    fill: { color: C.teal },
  });
  // Title
  slide.addText(title, {
    x: 0.6, y: 0.25, w: 9, h: 0.55,
    fontSize: 26, fontFace: "Arial", bold: true, color: C.navy,
    margin: 0,
  });
  // Thin separator
  slide.addShape(pres.shapes.LINE, {
    x: 0.6, y: 0.85, w: 2.5, h: 0,
    line: { color: C.teal, width: 2.5 },
  });
}

// ============================================================
// HELPER: Add page number
// ============================================================
function addPageNum(slide, num, total, isDark = false) {
  slide.addText(`${num} / ${total}`, {
    x: 8.8, y: 5.25, w: 1, h: 0.3,
    fontSize: 9, fontFace: "Arial", color: isDark ? C.textLight : C.textMuted,
    align: "right", margin: 0,
  });
}

// ============================================================
// HELPER: Footer bar
// ============================================================
function addFooter(slide, isDark = false) {
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 5.42, w: 10, h: 0.205,
    fill: { color: isDark ? C.navyDark : C.iceBlueLight },
  });
  slide.addText("CNC-DMS | 寮管理システム機能概要", {
    x: 0.4, y: 5.42, w: 6, h: 0.205,
    fontSize: 7, fontFace: "Arial", color: isDark ? C.textLight : C.textMuted,
    margin: 0, valign: "middle",
  });
}

const TOTAL_SLIDES = 11;

// ============================================================
// SLIDE 1: TITLE
// ============================================================
{
  const slide = pres.addSlide();
  addDarkBg(slide);

  // Icon placeholder area (top center)
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 4.2, y: 0.7, w: 1.6, h: 1.6,
    fill: { color: C.white, transparency: 90 },
    line: { color: C.white, width: 1.5, transparency: 70 },
  });
  slide.addText("🏢", {
    x: 4.2, y: 0.75, w: 1.6, h: 1.5,
    fontSize: 48, align: "center", valign: "middle", margin: 0,
  });

  // Main title
  slide.addText("CNC寮管理システム", {
    x: 1, y: 2.4, w: 8, h: 0.7,
    fontSize: 38, fontFace: "Arial", bold: true, color: C.white,
    align: "center", margin: 0,
  });
  slide.addText("CNC Dormitory Management System", {
    x: 1, y: 3.05, w: 8, h: 0.4,
    fontSize: 14, fontFace: "Arial", color: C.iceBlue,
    align: "center", margin: 0, charSpacing: 3,
  });

  // Thin separator
  slide.addShape(pres.shapes.LINE, {
    x: 3.5, y: 3.6, w: 3, h: 0,
    line: { color: C.teal, width: 1.5 },
  });

  slide.addText("システム機能概要", {
    x: 1, y: 3.8, w: 8, h: 0.5,
    fontSize: 18, fontFace: "Arial", color: C.iceBlue,
    align: "center", margin: 0,
  });

  slide.addText("2026年7月 | 成果発表会", {
    x: 1, y: 4.5, w: 8, h: 0.35,
    fontSize: 11, fontFace: "Arial", color: C.textLight,
    align: "center", margin: 0,
  });

  addFooter(slide, true);
  addPageNum(slide, 1, TOTAL_SLIDES, true);
}

// ============================================================
// SLIDE 2: AGENDA
// ============================================================
{
  const slide = pres.addSlide();
  slide.background = { color: C.white };
  addLightHeader(slide, "発表の流れ");

  const items = [
    { num: "01", title: "システム概要", desc: "開発背景・課題・目的" },
    { num: "02", title: "システムアーキテクチャ", desc: "全体構成とレイヤー設計" },
    { num: "03", title: "技術スタック", desc: "バックエンド・フロントエンド・インフラ" },
    { num: "04", title: "主要機能一覧", desc: "14のバックエンドモジュール" },
    { num: "05", title: "コア業務プロセス", desc: "入寮・退寮・部屋移動・寮費計算" },
    { num: "06", title: "画面紹介", desc: "主要画面と UI/UX" },
    { num: "07", title: "データベース設計", desc: "16テーブル・ER構成" },
    { num: "08", title: "セキュリティ設計", desc: "JWT認証・監査証跡" },
    { num: "09", title: "成果まとめ", desc: "成果と今後の展望" },
  ];

  const cols = 3;
  const rows = 3;
  const cardW = 2.7;
  const cardH = 1.2;
  const startX = 0.55;
  const startY = 1.15;
  const gapX = 0.2;
  const gapY = 0.15;

  items.forEach((item, i) => {
    const col = i % cols;
    const row = Math.floor(i / cols);
    const x = startX + col * (cardW + gapX);
    const y = startY + row * (cardH + gapY);

    // Card bg
    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: cardW, h: cardH,
      fill: { color: C.bgLight },
      shadow: lightShadow(),
    });

    // Left accent
    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: 0.06, h: cardH,
      fill: { color: C.teal },
    });

    // Number
    slide.addText(item.num, {
      x: x + 0.2, y: y + 0.15, w: 0.5, h: 0.45,
      fontSize: 22, fontFace: "Arial", bold: true, color: C.teal,
      margin: 0,
    });

    // Title
    slide.addText(item.title, {
      x: x + 0.75, y: y + 0.18, w: cardW - 1.0, h: 0.35,
      fontSize: 13, fontFace: "Arial", bold: true, color: C.textDark,
      margin: 0,
    });

    // Description
    slide.addText(item.desc, {
      x: x + 0.75, y: y + 0.55, w: cardW - 1.0, h: 0.4,
      fontSize: 10, fontFace: "Arial", color: C.textMuted,
      margin: 0,
    });
  });

  addFooter(slide);
  addPageNum(slide, 2, TOTAL_SLIDES);
}

// ============================================================
// SLIDE 3: システム概要
// ============================================================
{
  const slide = pres.addSlide();
  slide.background = { color: C.white };
  addLightHeader(slide, "システム概要 — 開発背景と目的");

  // Left column: Issues
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0.5, y: 1.1, w: 4.2, h: 0.45,
    fill: { color: C.redLight },
  });
  slide.addText("💡 従来の課題（Excel・手作業管理）", {
    x: 0.7, y: 1.1, w: 3.8, h: 0.45,
    fontSize: 13, fontFace: "Arial", bold: true, color: C.red,
    margin: 0, valign: "middle",
  });

  const issues = [
    "空き状況（部屋ステータス）情報の非同期",
    "入寮申請・承認フローの非効率さ",
    "データ重複および入力エラーの頻発",
    "空き室管理の不透明さ",
    "寮費計算の複雑さとミス",
    "監査トレース（追跡）の困難さ",
  ];
  issues.forEach((text, i) => {
    slide.addText([
      { text: "● ", options: { color: C.red, fontSize: 10 } },
      { text, options: { fontSize: 11, color: C.textDark } },
    ], {
      x: 0.7, y: 1.7 + i * 0.4, w: 3.8, h: 0.35,
      margin: 0, valign: "middle",
    });
  });

  // Right column: Objectives
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 5.3, y: 1.1, w: 4.2, h: 0.45,
    fill: { color: C.tealLight },
  });
  slide.addText("🎯 システム化の目的", {
    x: 5.5, y: 1.1, w: 3.8, h: 0.45,
    fontSize: 13, fontFace: "Arial", bold: true, color: C.teal,
    margin: 0, valign: "middle",
  });

  const goals = [
    "入退寮管理の電子化（チェックイン/アウト/移動）",
    "リアルタイム空室管理と可視化",
    "Excel一括インポートによる移行効率化",
    "全操作の監査ログ管理と追跡可能性確保",
    "入居日数に基づく寮費自動計算",
    "長期入居者の警告・値上げ判断支援",
  ];
  goals.forEach((text, i) => {
    slide.addText([
      { text: "✓ ", options: { color: C.teal, fontSize: 10 } },
      { text, options: { fontSize: 11, color: C.textDark } },
    ], {
      x: 5.5, y: 1.7 + i * 0.4, w: 3.8, h: 0.35,
      margin: 0, valign: "middle",
    });
  });

  // Bottom: management targets
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0.5, y: 4.15, w: 9, h: 0.9,
    fill: { color: C.bgLight },
  });
  slide.addText("管理対象", {
    x: 0.75, y: 4.2, w: 1.5, h: 0.35,
    fontSize: 12, fontFace: "Arial", bold: true, color: C.navy, margin: 0,
  });

  const targets = [
    { label: "寮", value: "約15戸（3DK）" },
    { label: "部屋", value: "1戸最大3名" },
    { label: "入居者", value: "日本社員・中国出張社員" },
    { label: "寮費", value: "日割り計算・月次請求" },
    { label: "地域", value: "東京・大阪" },
  ];
  targets.forEach((t, i) => {
    const tx = 0.75 + i * 1.75;
    slide.addText(t.label, {
      x: tx, y: 4.52, w: 1.6, h: 0.25,
      fontSize: 9, fontFace: "Arial", bold: true, color: C.teal, margin: 0,
    });
    slide.addText(t.value, {
      x: tx, y: 4.72, w: 1.6, h: 0.25,
      fontSize: 9, fontFace: "Arial", color: C.textDark, margin: 0,
    });
  });

  addFooter(slide);
  addPageNum(slide, 3, TOTAL_SLIDES);
}

// ============================================================
// SLIDE 4: システムアーキテクチャ
// ============================================================
{
  const slide = pres.addSlide();
  slide.background = { color: C.white };
  addLightHeader(slide, "システムアーキテクチャ — SPA + REST API");

  // Architecture boxes
  const layers = [
    { label: "ブラウザ", sub: "Vue 3 SPA", color: C.teal, y: 1.1 },
    { label: "Nginx", sub: "静的ファイル配信 + リバースプロキシ", color: "0891B2", y: 1.85 },
    { label: "Spring Boot API", sub: "Java 21 · REST API · JWT認証", color: C.navy, y: 2.6 },
    { label: "MySQL 8.0", sub: "Flyway マイグレーション管理", color: "4338CA", y: 3.35 },
  ];

  layers.forEach((layer) => {
    slide.addShape(pres.shapes.RECTANGLE, {
      x: 1.5, y: layer.y, w: 7, h: 0.62,
      fill: { color: layer.color },
      shadow: lightShadow(),
    });
    slide.addText(layer.label, {
      x: 1.7, y: layer.y + 0.05, w: 2.2, h: 0.28,
      fontSize: 13, fontFace: "Arial", bold: true, color: C.white, margin: 0,
    });
    slide.addText(layer.sub, {
      x: 1.7, y: layer.y + 0.32, w: 6.4, h: 0.25,
      fontSize: 9, fontFace: "Arial", color: "CADCFC", margin: 0,
    });

    // Arrow between layers
    if (layer.y < 3.35) {
      slide.addText("▼", {
        x: 4.7, y: layer.y + 0.58, w: 0.6, h: 0.18,
        fontSize: 10, color: C.textMuted, align: "center", margin: 0,
      });
    }
  });

  // Right side: layer details
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0.5, y: 4.1, w: 9, h: 1.05,
    fill: { color: C.bgLight },
  });

  const layerDetails = [
    { layer: "Controller", pkg: "com.cnc.dms.controller", role: "HTTP受付・入力検証" },
    { layer: "Service", pkg: "com.cnc.dms.service", role: "ビジネスロジック・TX管理" },
    { layer: "Mapper", pkg: "com.cnc.dms.mapper", role: "SQLマッピング・DBアクセス" },
    { layer: "Entity/DTO", pkg: "com.cnc.dms.entity/dto", role: "DB/転送オブジェクト" },
  ];

  slide.addText("バックエンド レイヤー構成", {
    x: 0.7, y: 4.15, w: 4, h: 0.25,
    fontSize: 10, fontFace: "Arial", bold: true, color: C.navy, margin: 0,
  });

  layerDetails.forEach((ld, i) => {
    const lx = 0.7 + i * 2.15;
    slide.addText(ld.layer, {
      x: lx, y: 4.4, w: 2, h: 0.22,
      fontSize: 10, fontFace: "Arial", bold: true, color: C.teal, margin: 0,
    });
    slide.addText(ld.role, {
      x: lx, y: 4.6, w: 2, h: 0.22,
      fontSize: 8.5, fontFace: "Arial", color: C.textDark, margin: 0,
    });
    slide.addText(ld.pkg, {
      x: lx, y: 4.78, w: 2, h: 0.22,
      fontSize: 7.5, fontFace: "Consolas", color: C.textMuted, margin: 0,
    });
  });

  addFooter(slide);
  addPageNum(slide, 4, TOTAL_SLIDES);
}

// ============================================================
// SLIDE 5: 技術スタック
// ============================================================
{
  const slide = pres.addSlide();
  slide.background = { color: C.white };
  addLightHeader(slide, "技術スタック");

  const stacks = [
    {
      title: "バックエンド",
      color: C.teal,
      bgColor: C.tealLight,
      items: [
        "Java 21",
        "Spring Boot 3.5.14",
        "Spring Security + JWT",
        "MyBatis 3.0.5",
        "MySQL Connector 8.0",
        "Apache POI (Excel処理)",
        "Flyway (DB Migration)",
        "Lombok",
      ],
    },
    {
      title: "フロントエンド",
      color: C.navy,
      bgColor: C.iceBlueLight,
      items: [
        "Vue 3 (Composition API)",
        "Vite (ビルドツール)",
        "Element Plus (UI)",
        "Axios (HTTP Client)",
        "Pinia (状態管理)",
        "Vue Router 4",
        "dayjs (日付操作)",
      ],
    },
    {
      title: "インフラ",
      color: C.coral,
      bgColor: C.coralLight,
      items: [
        "AWS Lightsail",
        "Nginx (Web/Proxy)",
        "MySQL 8.0",
        "Docker",
        "Maven 3 (Build)",
        "Git (Version Control)",
      ],
    },
  ];

  const cardW = 2.8;
  const cardH = 4.0;
  const startX = 0.55;
  const gap = 0.25;

  stacks.forEach((stack, i) => {
    const x = startX + i * (cardW + gap);
    const y = 1.1;

    // Card
    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: cardW, h: cardH,
      fill: { color: C.white },
      shadow: cardShadow(),
    });

    // Header
    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: cardW, h: 0.55,
      fill: { color: stack.color },
    });
    slide.addText(stack.title, {
      x: x + 0.15, y, w: cardW - 0.3, h: 0.55,
      fontSize: 14, fontFace: "Arial", bold: true, color: C.white,
      margin: 0, valign: "middle",
    });

    // Items
    stack.items.forEach((item, j) => {
      slide.addText([
        { text: "▸ ", options: { color: stack.color, fontSize: 10 } },
        { text: item, options: { fontSize: 11, color: C.textDark } },
      ], {
        x: x + 0.15, y: y + 0.7 + j * 0.38, w: cardW - 0.3, h: 0.35,
        margin: 0, valign: "middle",
      });
    });
  });

  addFooter(slide);
  addPageNum(slide, 5, TOTAL_SLIDES);
}

// ============================================================
// SLIDE 6: 主要機能一覧
// ============================================================
{
  const slide = pres.addSlide();
  slide.background = { color: C.white };
  addLightHeader(slide, "主要機能一覧 — 14のバックエンドモジュール");

  const modules = [
    { name: "認証", desc: "ログイン/JWT発行", color: C.teal },
    { name: "ユーザー管理", desc: "システムユーザーCRUD", color: C.teal },
    { name: "部署管理", desc: "部署CRUD・階層構造", color: C.navy },
    { name: "社員管理", desc: "社員情報・初回利用日", color: C.navy },
    { name: "寮管理", desc: "寮マスタ・地域別管理", color: C.teal },
    { name: "部屋管理", desc: "部屋CRUD・定員管理", color: C.teal },
    { name: "入居記録管理", desc: "チェックイン/アウト/移動", color: C.coral },
    { name: "カレンダー", desc: "月別入居状況可視化", color: C.coral },
    { name: "空室管理", desc: "空室一覧・検索", color: C.green },
    { name: "寮費管理", desc: "寮費計算・請求一覧", color: C.green },
    { name: "レポート", desc: "サマリー/占有率", color: "7C3AED" },
    { name: "操作ログ", desc: "監査証跡参照", color: "7C3AED" },
    { name: "管理者", desc: "寮管理者設定", color: C.navy },
    { name: "インポート/エクスポート", desc: "Excel取込/CSV出力", color: "7C3AED" },
  ];

  const cols = 4;
  const cardW = 2.1;
  const cardH = 0.72;
  const startX = 0.5;
  const startY = 1.1;
  const gapX = 0.18;
  const gapY = 0.14;

  modules.forEach((mod, i) => {
    const col = i % cols;
    const row = Math.floor(i / cols);
    const x = startX + col * (cardW + gapX);
    const y = startY + row * (cardH + gapY);

    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: cardW, h: cardH,
      fill: { color: C.white },
      shadow: lightShadow(),
    });
    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: 0.06, h: cardH,
      fill: { color: mod.color },
    });
    slide.addText(mod.name, {
      x: x + 0.2, y: y + 0.08, w: cardW - 0.4, h: 0.3,
      fontSize: 11, fontFace: "Arial", bold: true, color: C.textDark, margin: 0,
    });
    slide.addText(mod.desc, {
      x: x + 0.2, y: y + 0.38, w: cardW - 0.4, h: 0.25,
      fontSize: 8.5, fontFace: "Arial", color: C.textMuted, margin: 0,
    });
  });

  // Bottom stats - move down to 4.9
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0.5, y: 4.8, w: 9, h: 0.55,
    fill: { color: C.bgLight },
  });
  const stats = [
    { value: "14", label: "Controller" },
    { value: "14", label: "Service" },
    { value: "21", label: "画面 (Views)" },
    { value: "30+", label: "API エンドポイント" },
    { value: "16", label: "DB テーブル" },
  ];
  stats.forEach((s, i) => {
    const sx = 0.8 + i * 1.8;
    slide.addText(s.value, {
      x: sx, y: 4.82, w: 1.5, h: 0.28,
      fontSize: 17, fontFace: "Arial", bold: true, color: C.teal, align: "center", margin: 0,
    });
    slide.addText(s.label, {
      x: sx, y: 5.08, w: 1.5, h: 0.2,
      fontSize: 8.5, fontFace: "Arial", color: C.textMuted, align: "center", margin: 0,
    });
  });

  addFooter(slide);
  addPageNum(slide, 6, TOTAL_SLIDES);
}

// ============================================================
// SLIDE 7: コア業務プロセス
// ============================================================
{
  const slide = pres.addSlide();
  slide.background = { color: C.white };
  addLightHeader(slide, "コア業務プロセス");

  // Process 1: Check-in
  const processes = [
    {
      title: "入寮プロセス",
      color: C.teal,
      bgColor: C.tealLight,
      steps: ["社員選択", "空室選択", "チェックイン日入力", "重複チェック", "登録確定"],
      constraints: ["同一部屋・同一期間の重複禁止", "性別不一致禁止（男性寮/女性寮）", "部屋定員超過禁止"],
      y: 1.1,
    },
    {
      title: "退寮プロセス",
      color: C.coral,
      bgColor: C.coralLight,
      steps: ["入居記録選択", "退寮日入力", "寮費自動計算", "退寮確定"],
      constraints: ["退寮日設定 → 部屋ステータス更新", "寮費 = (退寮日 - 入寮日 + 1) × 日割単価"],
      y: 2.5,
    },
    {
      title: "部屋移動プロセス",
      color: C.navy,
      bgColor: C.iceBlueLight,
      steps: ["入居記録選択", "移動先部屋選択", "空き確認", "移動処理"],
      constraints: ["元部屋のチェックアウト", "新部屋のチェックイン", "入居記録の更新"],
      y: 3.9,
    },
  ];

  processes.forEach((proc) => {
    const y = proc.y;

    // Title
    slide.addShape(pres.shapes.RECTANGLE, {
      x: 0.5, y, w: 2.0, h: 1.2,
      fill: { color: proc.color },
      shadow: lightShadow(),
    });
    slide.addText(proc.title, {
      x: 0.5, y: y + 0.35, w: 2.0, h: 0.5,
      fontSize: 13, fontFace: "Arial", bold: true, color: C.white, align: "center", valign: "middle", margin: 0,
    });

    // Steps (horizontal flow)
    proc.steps.forEach((step, i) => {
      const sx = 2.8 + i * 1.25;
      const sy = y + 0.12;

      slide.addShape(pres.shapes.RECTANGLE, {
        x: sx, y: sy, w: 1.1, h: 0.45,
        fill: { color: proc.bgColor },
      });
      slide.addText(step, {
        x: sx, y: sy, w: 1.1, h: 0.45,
        fontSize: 8.5, fontFace: "Arial", color: C.textDark, align: "center", valign: "middle", margin: 0,
      });

      if (i < proc.steps.length - 1) {
        slide.addText("→", {
          x: sx + 1.05, y: sy, w: 0.25, h: 0.45,
          fontSize: 9, color: C.textMuted, align: "center", valign: "middle", margin: 0,
        });
      }
    });

    // Constraints
    slide.addText("制約・処理:", {
      x: 2.8, y: y + 0.6, w: 1.3, h: 0.2,
      fontSize: 8.5, fontFace: "Arial", bold: true, color: proc.color, margin: 0,
    });
    proc.constraints.forEach((c, i) => {
      const isMultiCol = proc.constraints.length > 2;
      const col = isMultiCol ? (i < 2 ? i : 0) : 0;
      const row = isMultiCol ? (i >= 2 ? 1 : 0) : i;
      const cx = 4.2 + col * 2.7;
      const cy = y + 0.6 + row * 0.22;
      slide.addText([
        { text: "• ", options: { color: proc.color, fontSize: 8 } },
        { text: c, options: { fontSize: 8, color: C.textMuted } },
      ], {
        x: cx, y: cy, w: 2.6, h: 0.22, margin: 0,
      });
    });
  });

  addFooter(slide);
  addPageNum(slide, 7, TOTAL_SLIDES);
}

// ============================================================
// SLIDE 8: 画面紹介
// ============================================================
{
  const slide = pres.addSlide();
  slide.background = { color: C.white };
  addLightHeader(slide, "画面紹介 — 主要 UI");

  const screens = [
    {
      title: "ダッシュボード",
      desc: "11種のクイックリンクカード、\nウェルカムバナー表示",
      color: C.teal,
      icon: "🏠",
    },
    {
      title: "カレンダー",
      desc: "月別入居状況の色分け可視化、\n空室クリックでチェックイン",
      color: C.coral,
      icon: "📅",
    },
    {
      title: "入居記録管理",
      desc: "チェックイン/アウト/移動、\n長期利用情報の管理",
      color: C.navy,
      icon: "📋",
    },
    {
      title: "レポート",
      desc: "サマリー統計 + 寮別占有率\nプログレスバー表示",
      color: "7C3AED",
      icon: "📊",
    },
    {
      title: "インポート",
      desc: "Excel一括取込（4種別対応）\nエラー詳細表示",
      color: C.green,
      icon: "📥",
    },
    {
      title: "エクスポート",
      desc: "CSV出力（入居者/請求/空室）\nBOM付きExcel互換",
      color: "0891B2",
      icon: "📤",
    },
  ];

  const cols = 3;
  const cardW = 2.85;
  const cardH = 1.7;
  const startX = 0.55;
  const startY = 1.1;
  const gapX = 0.2;
  const gapY = 0.2;

  screens.forEach((screen, i) => {
    const col = i % cols;
    const row = Math.floor(i / cols);
    const x = startX + col * (cardW + gapX);
    const y = startY + row * (cardH + gapY);

    // Card
    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: cardW, h: cardH,
      fill: { color: C.white },
      shadow: cardShadow(),
    });

    // Top accent
    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: cardW, h: 0.06,
      fill: { color: screen.color },
    });

    // Icon
    slide.addText(screen.icon, {
      x: x + 0.15, y: y + 0.2, w: 0.55, h: 0.55,
      fontSize: 24, align: "center", valign: "middle", margin: 0,
    });

    // Title
    slide.addText(screen.title, {
      x: x + 0.8, y: y + 0.2, w: cardW - 1.0, h: 0.35,
      fontSize: 13, fontFace: "Arial", bold: true, color: C.textDark, margin: 0,
    });

    // Description
    slide.addText(screen.desc, {
      x: x + 0.15, y: y + 0.85, w: cardW - 0.3, h: 0.65,
      fontSize: 10, fontFace: "Arial", color: C.textMuted, margin: 0,
    });
  });

  addFooter(slide);
  addPageNum(slide, 8, TOTAL_SLIDES);
}

// ============================================================
// SLIDE 9: データベース設計
// ============================================================
{
  const slide = pres.addSlide();
  slide.background = { color: C.white };
  addLightHeader(slide, "データベース設計");

  // Left: table list
  const tables = [
    { name: "tbl_user", desc: "ユーザーマスタ", cat: "system" },
    { name: "tbl_department", desc: "部署マスタ", cat: "master" },
    { name: "tbl_employee", desc: "社員マスタ", cat: "master" },
    { name: "tbl_dormitory", desc: "寮マスタ", cat: "master" },
    { name: "tbl_room", desc: "部屋マスタ", cat: "master" },
    { name: "tbl_resident_record", desc: "入居記録", cat: "core" },
    { name: "tbl_billing", desc: "請求管理", cat: "core" },
    { name: "tbl_fixture", desc: "備品マスタ", cat: "master" },
    { name: "tbl_fixture_inventory", desc: "備品棚卸", cat: "core" },
    { name: "tbl_fixture_storage", desc: "備品保管", cat: "core" },
    { name: "tbl_dorm_manager", desc: "寮管理者", cat: "core" },
    { name: "tbl_operation_log", desc: "操作ログ", cat: "audit" },
    { name: "tbl_change_history", desc: "変更履歴", cat: "audit" },
    { name: "tbl_import_log", desc: "インポートログ", cat: "audit" },
    { name: "mst_region", desc: "地域マスタ", cat: "master" },
    { name: "mst_system_config", desc: "システム設定", cat: "system" },
  ];

  const catColors = {
    master: C.navy,
    core: C.coral,
    audit: "7C3AED",
    system: C.teal,
  };

  slide.addText("テーブル一覧 (16テーブル)", {
    x: 0.5, y: 1.1, w: 4.5, h: 0.35,
    fontSize: 12, fontFace: "Arial", bold: true, color: C.navy, margin: 0,
  });

  tables.forEach((t, i) => {
    const col = Math.floor(i / 8);
    const row = i % 8;
    const x = 0.5 + col * 2.3;
    const y = 1.55 + row * 0.42;

    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: 0.1, h: 0.1,
      fill: { color: catColors[t.cat] },
    });
    slide.addText([
      { text: t.name, options: { fontSize: 9, fontFace: "Consolas", bold: true, color: C.textDark } },
      { text: `  ${t.desc}`, options: { fontSize: 9, color: C.textMuted } },
    ], {
      x: x + 0.18, y: y - 0.03, w: 2.0, h: 0.35,
      margin: 0, valign: "middle",
    });
  });

  // Right: ER overview - adjust height
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 5.3, y: 1.1, w: 4.2, h: 3.1,
    fill: { color: C.bgLight },
  });
  slide.addText("ER 概要", {
    x: 5.5, y: 1.15, w: 3.8, h: 0.3,
    fontSize: 12, fontFace: "Arial", bold: true, color: C.navy, margin: 0,
  });

  const erLines = [
    "tbl_department ──< tbl_employee",
    "tbl_dormitory ──< tbl_room",
    "tbl_room ──< tbl_resident_record",
    "tbl_resident_record >── tbl_employee",
    "tbl_resident_record ──< tbl_billing",
    "tbl_dormitory ──< tbl_dorm_manager",
    "tbl_operation_log ── 全操作記録",
    "tbl_change_history ── 全変更履歴",
  ];
  erLines.forEach((line, i) => {
    slide.addText(line, {
      x: 5.5, y: 1.5 + i * 0.34, w: 3.8, h: 0.3,
      fontSize: 8.5, fontFace: "Consolas", color: C.textDark, margin: 0,
    });
  });

  // Bottom: audit fields - moved lower
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0.5, y: 4.7, w: 9, h: 0.55,
    fill: { color: C.bgLight },
  });
  slide.addText("監査フィールド（全テーブル共通）", {
    x: 0.7, y: 4.72, w: 3, h: 0.22,
    fontSize: 10, fontFace: "Arial", bold: true, color: C.navy, margin: 0,
  });
  const auditFields = ["create_by", "create_time", "update_by", "update_time"];
  auditFields.forEach((f, i) => {
    slide.addText(f, {
      x: 0.7 + i * 1.4, y: 4.95, w: 1.3, h: 0.22,
      fontSize: 9, fontFace: "Consolas", color: C.teal, margin: 0,
    });
  });

  slide.addText("Flyway バージョン管理 (V001〜V016)", {
    x: 6.5, y: 4.72, w: 2.8, h: 0.22,
    fontSize: 9, fontFace: "Arial", color: C.textMuted, align: "right", margin: 0,
  });

  addFooter(slide);
  addPageNum(slide, 9, TOTAL_SLIDES);
}

// ============================================================
// SLIDE 10: セキュリティ設計
// ============================================================
{
  const slide = pres.addSlide();
  slide.background = { color: C.white };
  addLightHeader(slide, "セキュリティ設計");

  // Left: JWT Auth flow
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0.5, y: 1.1, w: 4.3, h: 1.2,
    fill: { color: C.bgLight },
  });
  slide.addText("JWT 認証フロー", {
    x: 0.7, y: 1.15, w: 3.8, h: 0.3,
    fontSize: 12, fontFace: "Arial", bold: true, color: C.navy, margin: 0,
  });

  const authSteps = [
    { step: "①", text: "ログイン → ID/PW検証" },
    { step: "②", text: "JWT トークン発行" },
    { step: "③", text: "localStorage に保存" },
    { step: "④", text: "全リクエストに Bearer 付与" },
    { step: "⑤", text: "サーバー側でトークン検証" },
  ];
  authSteps.forEach((s, i) => {
    slide.addText([
      { text: s.step + " ", options: { color: C.teal, bold: true, fontSize: 10 } },
      { text: s.text, options: { fontSize: 10, color: C.textDark } },
    ], {
      x: 0.7, y: 1.5 + i * 0.26, w: 3.8, h: 0.25, margin: 0,
    });
  });

  // Right: Spring Security
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 5.2, y: 1.1, w: 4.3, h: 1.6,
    fill: { color: C.bgLight },
  });
  slide.addText("Spring Security 設定", {
    x: 5.4, y: 1.15, w: 3.8, h: 0.3,
    fontSize: 12, fontFace: "Arial", bold: true, color: C.navy, margin: 0,
  });

  const secItems = [
    { label: "CORS", value: "localhost:5173 許可" },
    { label: "CSRF", value: "無効（SPA + JWT）" },
    { label: "Session", value: "STATELESS" },
    { label: "JWT Filter", value: "OncePerRequestFilter" },
    { label: "認証不要", value: "/api/auth/**, /test/**" },
    { label: "認証必要", value: "上記以外の全パス" },
  ];
  secItems.forEach((s, i) => {
    slide.addText(s.label, {
      x: 5.4, y: 1.5 + i * 0.24, w: 1.2, h: 0.22,
      fontSize: 9, fontFace: "Arial", bold: true, color: C.coral, margin: 0,
    });
    slide.addText(s.value, {
      x: 6.6, y: 1.5 + i * 0.24, w: 2.7, h: 0.22,
      fontSize: 9, fontFace: "Arial", color: C.textDark, margin: 0,
    });
  });

  // Bottom: Audit Trail
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0.5, y: 2.9, w: 9, h: 1.5,
    fill: { color: C.bgLight },
  });
  slide.addText("監査証跡（Audit Trail）", {
    x: 0.7, y: 2.95, w: 4, h: 0.3,
    fontSize: 12, fontFace: "Arial", bold: true, color: C.navy, margin: 0,
  });

  const auditDetails = [
    { title: "tbl_operation_log", desc: "全API操作のリクエスト/レスポンスを記録。操作者ID、操作種別、対象種別、変更内容を保存。" },
    { title: "tbl_change_history", desc: "データ変更前後のJSON比較を保存。全テーブルの変更履歴を追跡可能。" },
    { title: "監査フィールド", desc: "全テーブルに create_by, create_time, update_by, update_time を保持。" },
  ];
  auditDetails.forEach((a, i) => {
    slide.addText(a.title, {
      x: 0.7, y: 3.3 + i * 0.38, w: 2.5, h: 0.25,
      fontSize: 10, fontFace: "Arial", bold: true, color: C.teal, margin: 0,
    });
    slide.addText(a.desc, {
      x: 3.3, y: 3.3 + i * 0.38, w: 6.0, h: 0.3,
      fontSize: 9, fontFace: "Arial", color: C.textDark, margin: 0,
    });
  });

  // Frontend guard
  slide.addText("フロントエンド認証制御", {
    x: 0.7, y: 4.5, w: 3, h: 0.25,
    fontSize: 11, fontFace: "Arial", bold: true, color: C.navy, margin: 0,
  });
  slide.addText("Vue Router beforeEach ガード | ルートメタデータ requiresAuth | 401 → /login リダイレクト", {
    x: 0.7, y: 4.75, w: 8.5, h: 0.25,
    fontSize: 9, fontFace: "Arial", color: C.textMuted, margin: 0,
  });

  addFooter(slide);
  addPageNum(slide, 10, TOTAL_SLIDES);
}

// ============================================================
// SLIDE 11: 成果まとめ
// ============================================================
{
  const slide = pres.addSlide();
  addDarkBg(slide);

  slide.addText("成果まとめ", {
    x: 1, y: 0.4, w: 8, h: 0.55,
    fontSize: 28, fontFace: "Arial", bold: true, color: C.white,
    align: "center", margin: 0,
  });

  // Achievement cards
  const achievements = [
    { num: "16", label: "DBテーブル", sub: "Flyway管理" },
    { num: "30+", label: "APIエンドポイント", sub: "RESTful設計" },
    { num: "21", label: "画面数", sub: "Vue 3 SPA" },
    { num: "14", label: "機能モジュール", sub: "業務網羅" },
  ];

  const cardW = 1.9;
  const startX = 0.8;
  const gap = 0.35;

  achievements.forEach((a, i) => {
    const x = startX + i * (cardW + gap);
    const y = 1.2;

    slide.addShape(pres.shapes.RECTANGLE, {
      x, y, w: cardW, h: 1.5,
      fill: { color: C.white, transparency: 10 },
      line: { color: C.iceBlue, width: 0.5, transparency: 70 },
    });

    slide.addText(a.num, {
      x, y: y + 0.15, w: cardW, h: 0.55,
      fontSize: 32, fontFace: "Arial", bold: true, color: C.teal,
      align: "center", margin: 0,
    });
    slide.addText(a.label, {
      x, y: y + 0.72, w: cardW, h: 0.3,
      fontSize: 12, fontFace: "Arial", bold: true, color: C.white,
      align: "center", margin: 0,
    });
    slide.addText(a.sub, {
      x, y: y + 1.0, w: cardW, h: 0.25,
      fontSize: 9, fontFace: "Arial", color: C.iceBlue,
      align: "center", margin: 0,
    });
  });

  // Key achievements
  slide.addText("主な成果", {
    x: 0.8, y: 2.95, w: 3, h: 0.35,
    fontSize: 16, fontFace: "Arial", bold: true, color: C.white, margin: 0,
  });

  const keyAchievements = [
    "Excel・手作業管理から完全電子化を実現",
    "入退寮・部屋移動のシステム化による業務効率向上",
    "カレンダーUIによる空室状況のリアルタイム可視化",
    "寮費の自動計算による正確性とスピードの両立",
    "JWT認証 + 監査証跡によるセキュリティと追跡性の確保",
    "Excel一括インポートによるスムーズな移行をサポート",
  ];
  keyAchievements.forEach((text, i) => {
    slide.addText([
      { text: "✓ ", options: { color: C.teal, fontSize: 11 } },
      { text, options: { fontSize: 11, color: C.iceBlue } },
    ], {
      x: 0.8, y: 3.35 + i * 0.28, w: 8.5, h: 0.26, margin: 0,
    });
  });

  // Thank you
  slide.addShape(pres.shapes.LINE, {
    x: 3.5, y: 5.0, w: 3, h: 0,
    line: { color: C.teal, width: 1 },
  });
  slide.addText("ご清聴ありがとうございました", {
    x: 1, y: 5.05, w: 8, h: 0.4,
    fontSize: 14, fontFace: "Arial", color: C.iceBlue,
    align: "center", margin: 0,
  });

  addFooter(slide, true);
  addPageNum(slide, 11, TOTAL_SLIDES, true);
}

// ============================================================
// GENERATE
// ============================================================
pres.writeFile({ fileName: "CNC-DMS_システム機能概要.pptx" })
  .then(() => console.log("✅ Presentation saved: CNC-DMS_システム機能概要.pptx"))
  .catch((err) => console.error("❌ Error:", err));
