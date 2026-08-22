package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 寮費計算結果レスポンス DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentCalculateResponse {

    /** 計算対象年月 */
    private String billingMonth;

    /** 計算明細 */
    private List<RentItem> items;

    /** 計算対象件数 */
    private int totalCount;

    /** 計算成功件数 */
    private int successCount;

    /** エラー件数 */
    private int errorCount;

    /** 合計金額 */
    private BigDecimal totalAmount;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RentItem {
        private Long billingId;
        private Long residentRecordId;
        private String empName;
        private String empNo;
        private String dormName;
        private String roomNumber;
        private Integer daysCount;
        private BigDecimal dailyRate;
        private BigDecimal amount;
        private String status;
        private String message;
    }
}
