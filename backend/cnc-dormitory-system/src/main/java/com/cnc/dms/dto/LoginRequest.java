package com.cnc.dms.dto;

import com.fasterxml.jackson.annotation.JsonSetter;

/**
 * ログインリクエスト
 */
public class LoginRequest {
    private String userid;
    private String password;

    public LoginRequest() {}
    public LoginRequest(String userid, String password) {
        this.userid = userid;
        this.password = password;
    }
    public String getUserid() { return userid; }

    @JsonSetter("username")
    public void setUsername(String username) { this.userid = username; }

    @JsonSetter("userid")
    public void setUserid(String userid) { this.userid = userid; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
