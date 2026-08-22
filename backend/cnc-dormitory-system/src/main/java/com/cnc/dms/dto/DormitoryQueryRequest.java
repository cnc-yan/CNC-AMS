package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 寮問い合わせリクエスト
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DormitoryQueryRequest {
    private String dormName;
    private String region;
    private Integer status;
    private Integer pageNum;
    private Integer pageSize;
}
