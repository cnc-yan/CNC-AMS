package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 責任者情報レスポンス DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManagerResponse {

    private Long id;
    private Long dormitoryId;
    private String dormName;
    private Long employeeId;
    private String empName;
    private String empNo;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private Long version;
}
