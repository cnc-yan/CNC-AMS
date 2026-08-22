package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 社員作成リクエスト
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeCreateRequest {
    private String empNo;
    private String empName;
    private String gender;
    private String nationality;
    private Long deptId;
    private String phone;
    private String email;
    private LocalDate hireDate;
    private String createBy;
}
