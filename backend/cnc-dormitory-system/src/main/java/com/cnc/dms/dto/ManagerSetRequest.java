package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 責任者設定リクエスト DTO
 * API-401: PUT /api/managers
 * 機能F304: 責任者管理（設定・変更・解除）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManagerSetRequest {

    /** 責任者ID（変更・解除時に必須） */
    private Long id;

    /** 寮ID（設定時に必須） */
    private Long dormitoryId;

    /** 社員ID（設定・変更時に必須） */
    private Long employeeId;

    /** 開始日（設定時に必須） */
    private LocalDate startDate;

    /** 終了日（解除時に設定） */
    private LocalDate endDate;

    /** 操作種別: SET / CHANGE / RELEASE */
    private String action;

    /** 楽観ロック用バージョン（変更・解除時に必須） */
    private Long version;

    /** 操作者ID */
    private String updateBy;
}
