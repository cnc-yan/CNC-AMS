package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * カレンダー occupancy レスポンス DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarOccupancyResponse {

    private Integer year;
    private Integer month;
    private Long dormitoryId;
    private String dormitoryName;
    private Integer dormitoryStatus;
    private List<RoomOccupancy> rooms;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoomOccupancy {
        private Long roomId;
        private String roomNumber;
        private Integer capacity;
        private BigDecimal dailyRate;
        /**
         * 部屋ステータス (1=使用可, 0=使用不可 等)
         */
        private Integer roomStatus;
        /**
         * Key: 日付 (1-31)
         * Value: VACANT / OCCUPIED / CHECKIN / CHECKOUT
         */
        private Map<Integer, String> days;
        /**
         * Key: 日付 (1-31)
         * Value: その日の入居者数
         */
        private Map<Integer, Integer> dailyOccupancy;
        /**
         * Key: 日付 (1-31)
         * Value: その日の入居者情報リスト
         */
        private Map<Integer, List<OccupantInfo>> dailyOccupants;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OccupantInfo {
        private Long employeeId;
        private String empName;
        private String empNo;
        /** 実際の退去日（退去済みの場合のみ設定） */
        private LocalDate checkoutDate;
        /** 現在入居中かどうか（is_active=1 かつ checkout_date IS NULL） */
        private Boolean active;
    }
}
