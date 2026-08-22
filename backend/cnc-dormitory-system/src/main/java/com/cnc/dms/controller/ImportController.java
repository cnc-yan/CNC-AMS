package com.cnc.dms.controller;

import com.cnc.dms.dto.ExportQueryRequest;
import com.cnc.dms.dto.ExportResultResponse;
import com.cnc.dms.dto.ImportLogQueryRequest;
import com.cnc.dms.dto.ImportResultResponse;
import com.cnc.dms.dto.PageResponse;
import com.cnc.dms.dto.Result;
import com.cnc.dms.entity.ImportLog;
import com.cnc.dms.service.ExportService;
import com.cnc.dms.service.ImportService;
import com.cnc.dms.util.OperationLogHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Excelインポート / CSVエクスポート Controller
 * 設計書「10. Excelインポート」対応
 * API-601: POST /api/import/upload
 * API-602: GET /api/import/export
 */
@RestController
@RequestMapping("/api/import")
public class ImportController {

    private final ImportService importService;
    private final ExportService exportService;
    private final OperationLogHelper logHelper;

    public ImportController(ImportService importService, ExportService exportService, OperationLogHelper logHelper) {
        this.importService = importService;
        this.exportService = exportService;
        this.logHelper = logHelper;
    }

    /**
     * Excelファイルをアップロードしてインポートする
     *
     * POST /api/import/upload?importType=DORMITORY&createBy=admin
     *
     * @param file       アップロードするExcelファイル
     * @param importType インポート種別 (DORMITORY/ROOM/EMPLOYEE/RESIDENT/BILLING)
     * @param createBy   操作者ID
     * @return インポート結果
     */
    @PostMapping("/upload")
    public Result<ImportResultResponse> uploadExcel(@RequestParam("file") MultipartFile file,
                                                     @RequestParam("importType") String importType,
                                                     @RequestParam(value = "createBy", defaultValue = "system") String createBy,
                                                     HttpServletRequest httpRequest) {
        try {
            // ファイル検証
            if (file.isEmpty()) {
                return Result.fail("ファイルが空です");
            }
            String fileName = file.getOriginalFilename();
            if (fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))) {
                return Result.fail("Excelファイル（.xlsx/.xls）のみアップロード可能です");
            }

            ImportResultResponse result = importService.importExcel(file, importType, createBy);
            logHelper.recordSuccess("IMPORT", importType, null,
                    "CSV取込: type=" + importType + ", file=" + fileName, null, httpRequest);
            return Result.success(result, "インポート処理完了");
        } catch (IllegalArgumentException e) {
            logHelper.recordFailure("IMPORT", importType, null,
                    "CSV取込失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (Exception e) {
            logHelper.recordFailure("IMPORT", importType, null,
                    "CSV取込失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("インポート失敗", e.getMessage());
        }
    }

    /**
     * インポート履歴をIDで検索
     */
    @GetMapping("/{id}")
    public Result<ImportLog> getById(@PathVariable Long id) {
        try {
            ImportLog log = importService.findById(id);
            if (log == null) {
                return Result.fail("インポートログが存在しません");
            }
            return Result.success(log);
        } catch (IllegalArgumentException e) {
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (Exception e) {
            return Result.fail("検索失敗", e.getMessage());
        }
    }

    /**
     * インポート履歴一覧を取得
     */
    @GetMapping("/list")
    public Result<PageResponse<ImportLog>> listImportLogs(ImportLogQueryRequest query) {
        try {
            PageResponse<ImportLog> page = importService.listImportLogs(query);
            return Result.success(page);
        } catch (Exception e) {
            return Result.fail("検索失敗", e.getMessage());
        }
    }

    /**
     * CSVデータをエクスポートする
     *
     * API-602: GET /api/import/export
     * 機能F602: CSV出力（入退寮履歴・寮費・空室一覧）
     *
     * @param exportType 出力種別 (RESIDENT / BILLING / VACANCY)
     * @param billingMonth 対象年月 (yyyy-MM)
     * @param dormitoryId 寮ID（絞り込み）
     * @return CSVデータ
     */
    @GetMapping("/export")
    public Result<ExportResultResponse> exportCsv(
            @RequestParam("exportType") String exportType,
            @RequestParam(value = "billingMonth", required = false) String billingMonth,
            @RequestParam(value = "dormitoryId", required = false) Long dormitoryId,
            @RequestParam(value = "region", required = false) String region,
            HttpServletRequest httpRequest) {
        try {
            ExportQueryRequest request = ExportQueryRequest.builder()
                    .exportType(exportType)
                    .billingMonth(billingMonth)
                    .dormitoryId(dormitoryId)
                    .region(region)
                    .build();
            ExportResultResponse response = exportService.exportCsv(request);
            logHelper.recordSuccess("EXPORT", exportType, null,
                    "CSV出力: type=" + exportType, null, httpRequest);
            return Result.success(response, "CSV出力完了");
        } catch (IllegalArgumentException e) {
            logHelper.recordFailure("EXPORT", exportType, null,
                    "CSV出力失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (Exception e) {
            logHelper.recordFailure("EXPORT", exportType, null,
                    "CSV出力失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("CSV出力失敗", e.getMessage());
        }
    }
}
