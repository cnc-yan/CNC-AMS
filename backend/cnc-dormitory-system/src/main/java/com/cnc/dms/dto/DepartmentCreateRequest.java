package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 部門作成リクエスト
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentCreateRequest {
    private String deptCode;
    private String deptName;
    private String region;
    private Long parentId;
    private Integer sortOrder;
    private String createBy;
}
