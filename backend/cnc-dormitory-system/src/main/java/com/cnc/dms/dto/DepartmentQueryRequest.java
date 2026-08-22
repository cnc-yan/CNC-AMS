package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 部門問い合わせリクエスト
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentQueryRequest {
    private String deptCode;
    private String deptName;
    private String region;
    private Integer status;
    private Integer pageNum;
    private Integer pageSize;
}
