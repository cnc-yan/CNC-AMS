package com.cnc.dms.controller;

import com.cnc.dms.dto.RentCalculateRequest;
import com.cnc.dms.dto.RentCalculateResponse;
import com.cnc.dms.dto.Result;
import com.cnc.dms.service.BillingService;
import com.cnc.dms.util.OperationLogHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 寮費計算 Controller
 * API-501: POST /api/rents/calculate
 * 機能F401: 寮費管理（計算・再計算・履歴保存）
 */
@RestController
@RequestMapping("/api/rents")
public class RentController {

    private final BillingService billingService;
    private final OperationLogHelper logHelper;

    public RentController(BillingService billingService, OperationLogHelper logHelper) {
        this.billingService = billingService;
        this.logHelper = logHelper;
    }

    /**
     * 寮費を計算する
     *
     * POST /api/rents/calculate
     * リクエストボディ: { billingMonth: "2026-07", dormitoryId: 1, residentRecordId: null, updateBy: "admin" }
     */
    @PostMapping("/calculate")
    public Result<RentCalculateResponse> calculateRent(@RequestBody RentCalculateRequest request, HttpServletRequest httpRequest) {
        try {
            RentCalculateResponse response = billingService.calculateRent(request);
            logHelper.recordSuccess("BILLING_CONFIRM", "RENT",
                    request.getResidentRecordId() != null ? request.getResidentRecordId().toString() : null,
                    "寮費計算: month=" + request.getBillingMonth(), null, httpRequest);
            return Result.success(response, "寮費計算完了");
        } catch (IllegalArgumentException e) {
            logHelper.recordFailure("BILLING_CONFIRM", "RENT", null,
                    "寮費計算失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (RuntimeException e) {
            logHelper.recordFailure("BILLING_CONFIRM", "RENT", null,
                    "寮費計算失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("計算失敗", e.getMessage());
        } catch (Exception e) {
            return Result.fail("計算失敗", e.getMessage());
        }
    }

    /**
     * 寮費一覧を取得
     *
     * GET /api/rents/list?billingMonth=2026-07
     */
    @GetMapping("/list")
    public Result<RentCalculateResponse> listBilling(@RequestParam String billingMonth) {
        try {
            RentCalculateResponse response = billingService.getBillingList(billingMonth);
            return Result.success(response);
        } catch (IllegalArgumentException e) {
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (Exception e) {
            return Result.fail("検索失敗", e.getMessage());
        }
    }

    /**
     * 請求データを削除
     *
     * DELETE /api/rents/{id}
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest httpRequest) {
        try {
            int rows = billingService.deleteBilling(id);
            if (rows > 0) {
                logHelper.recordSuccess("DELETE", "BILLING", id.toString(),
                        "請求削除: id=" + id, null, httpRequest);
                return Result.success("成功", "請求データ削除成功");
            }
            return Result.fail("請求データ削除失敗");
        } catch (IllegalArgumentException e) {
            logHelper.recordFailure("DELETE", "BILLING", id.toString(),
                    "請求削除失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (RuntimeException e) {
            logHelper.recordFailure("DELETE", "BILLING", id.toString(),
                    "請求削除失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("削除失敗", e.getMessage());
        } catch (Exception e) {
            return Result.fail("削除失敗", e.getMessage());
        }
    }
}
