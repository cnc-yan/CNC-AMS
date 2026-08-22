package com.cnc.dms.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 責任者 Entity
 * 対応テーブル: tbl_dorm_manager
 * 設計根拠: 第7章「データベース概要設計」§7.4.5
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DormManager {

    private Long id;
    private Long dormitoryId;
    private Long employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private Long version;
    private String createBy;
    private LocalDateTime createTime;
    private String updateBy;
    private LocalDateTime updateTime;

    // 結合フィールド
    private String dormName;
    private String empName;
    private String empNo;
}
