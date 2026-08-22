package com.cnc.dms.service;

import com.cnc.dms.dto.RentCalculateRequest;
import com.cnc.dms.dto.RentCalculateResponse;

/**
 * 寮費計算 Service インターフェース
 * 機能F401: 寮費管理（計算・再計算・履歴保存）
 * 対応API: API-501 POST /api/rents/calculate
 */
public interface BillingService {

    /**
     * 寮費を計算する
     * 業務ルール: Rule-601（日割り計算）, Rule-602（再計算）, Rule-603（履歴保存）
     *
     * @param request 計算リクエスト
     * @return 計算結果
     */
    RentCalculateResponse calculateRent(RentCalculateRequest request);

    /**
     * 指定した対象年月の寮費一覧を取得
     */
    RentCalculateResponse getBillingList(String billingMonth);

    /**
     * 請求データを削除する
     *
     * @param id 請求ID
     * @return 削除件数
     */
    int deleteBilling(Long id);
}
