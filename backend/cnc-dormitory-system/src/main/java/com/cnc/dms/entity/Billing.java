package com.cnc.dms.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寮費請求 Entity
 * 対応テーブル: tbl_billing
 * 設計根拠: 第7章「データベース概要設計」§7.4.6 tbl_rent_history相当
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Billing {

    private Long id;
    private Long residentRecordId;
    private String billingMonth;
    private Integer daysCount;
    private BigDecimal dailyRate;
    private BigDecimal amount;
    private Integer status;
    private String notes;
    private Long version;
    private String createBy;
    private LocalDateTime createTime;
    private String updateBy;
    private LocalDateTime updateTime;

    // 結合フィールド
    private String empName;
    private String empNo;
    private String roomNumber;
    private String dormName;
}
