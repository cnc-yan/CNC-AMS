package com.cnc.dms.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ユーザー Entity
 * 対応テーブル: tbl_user
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private String userid;
    private String password;
    private String userName;
    private Boolean enabled;
    private String createBy;
    private LocalDateTime createTime;
    private String updateBy;
    private LocalDateTime updateTime;
}
