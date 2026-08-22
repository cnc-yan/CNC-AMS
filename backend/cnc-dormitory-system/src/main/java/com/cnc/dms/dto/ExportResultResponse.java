package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * CSVエクスポート結果レスポンス DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportResultResponse {

    /** CSVデータ（ヘッダー行含む） */
    private List<String[]> rows;

    /** 出力種別 */
    private String exportType;

    /** 総件数 */
    private int totalCount;

    /** CSVファイル名 */
    private String fileName;

    /** CSVヘッダー */
    private String[] headers;
}
