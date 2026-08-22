package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 社員問い合わせリクエスト
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeQueryRequest {
    private String empNo;
    private String empName;
    private Long deptId;
    private Integer empStatus;
    private Integer pageNum;
    private Integer pageSize;
}
