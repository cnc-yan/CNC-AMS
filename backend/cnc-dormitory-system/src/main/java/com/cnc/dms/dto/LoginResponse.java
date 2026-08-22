package com.cnc.dms.dto;

/**
 * ログイン応答
 */
public class LoginResponse {
    private boolean success;
    private String token;
    private String username;
    private String message;

    public LoginResponse() {}

    public LoginResponse(boolean success, String token, String username, String message) {
        this.success = success;
        this.token = token;
        this.username = username;
        this.message = message;
    }

    public static LoginResponse ok(String token, String username) {
        return new LoginResponse(true, token, username, "ログイン成功");
    }

    public static LoginResponse fail(String message) {
        return new LoginResponse(false, null, null, message);
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
