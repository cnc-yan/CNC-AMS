package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 寮費計算リクエスト DTO
 * API-501: POST /api/rents/calculate
 * 機能F401: 寮費管理（計算・再計算・履歴保存）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentCalculateRequest {

    /** 対象年月 (yyyy-MM) */
    private String billingMonth;

    /** 寮ID（指定時は特定の寮のみ計算） */
    private Long dormitoryId;

    /** 入居履歴ID（指定時は特定の入居者のみ計算） */
    private Long residentRecordId;

    /** 操作者ID */
    private String updateBy;
}
