package com.cnc.dms.service;

import com.cnc.dms.dto.ExportQueryRequest;
import com.cnc.dms.dto.ExportResultResponse;

/**
 * CSVエクスポート Service インターフェース
 * 機能F602: CSV出力（入退寮履歴・寮費・空室一覧）
 * 対応API: API-602 GET /api/import/export
 */
public interface ExportService {

    /**
     * CSVデータをエクスポートする
     *
     * @param request エクスポート条件
     * @return CSVデータ（ヘッダー行＋データ行）
     */
    ExportResultResponse exportCsv(ExportQueryRequest request);
}
