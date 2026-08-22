package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CSVエクスポート検索条件 DTO
 * API-602: GET /api/import/export
 * 機能F602: CSV出力（入退寮履歴・寮費・空室一覧）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportQueryRequest {

    /** 出力種別: RESIDENT / BILLING / VACANCY */
    private String exportType;

    /** 対象年月 (yyyy-MM) */
    private String billingMonth;

    /** 寮ID（絞り込み） */
    private Long dormitoryId;

    /** 地域（絞り込み） */
    private String region;
}
