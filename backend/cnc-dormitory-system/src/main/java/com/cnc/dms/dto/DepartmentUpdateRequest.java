package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 部門更新リクエスト
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentUpdateRequest {
    private Long id;
    private String deptName;
    private String region;
    private Long parentId;
    private Integer sortOrder;
    private Integer status;
    private Long version;
    private String updateBy;
}
