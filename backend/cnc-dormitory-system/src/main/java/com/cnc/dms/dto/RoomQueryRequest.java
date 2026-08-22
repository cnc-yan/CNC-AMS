package com.cnc.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 部屋問い合わせリクエスト
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomQueryRequest {
    private Long dormitoryId;
    private String roomNumber;
    private Integer status;
    private Integer pageNum;
    private Integer pageSize;
}
