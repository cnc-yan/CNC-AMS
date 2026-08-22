package com.cnc.dms.controller;

import com.cnc.dms.dto.LoginRequest;
import com.cnc.dms.dto.LoginResponse;
import com.cnc.dms.dto.Result;
import com.cnc.dms.service.UserService;
import com.cnc.dms.util.OperationLogHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller that handles authentication related endpoints.
 * Provides login and current user information endpoints.
 *
 * @author CNC DMS Team
 */
@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final UserService userService;
    private final OperationLogHelper logHelper;

    /**
     * Constructs a new LoginController with the specified services.
     *
     * @param userService the service responsible for user authentication and management
     * @param logHelper   the helper for operation log recording
     */
    public LoginController(UserService userService, OperationLogHelper logHelper) {
        this.userService = userService;
        this.logHelper = logHelper;
    }

    /**
     * Authenticates a user based on the provided login credentials.
     * Records an operation log entry for every login attempt.
     *
     * @param request the login request containing username and password (must not be null)
     * @param httpRequest the HTTP servlet request to retrieve client IP
     * @return a {@link Result} containing the {@link LoginResponse}
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        LoginResponse response = userService.login(request);

        // 操作ログを記録
        logHelper.record(
                "LOGIN", "USER", request.getUserid(),
                response.isSuccess() ? "ログイン成功" : "ログイン失敗: " + response.getMessage(),
                response.isSuccess() ? 1 : 0,
                request.getUserid(),
                httpRequest);

        if (response.isSuccess()) {
            return Result.success(response);
        }
        return Result.fail(response.getMessage());
    }

    /**
     * 获取当前登录用户信息
     * 从Spring Security的SecurityContextHolder中获取认证对象
     *
     * @param authentication 当前认证对象（由Spring Security自动注入，可能为null）
     * @return 包含用户名的统一响应（未认证时返回null数据）
     */
    @GetMapping("/me")
    public Result<Map<String, Object>> getCurrentUser(Authentication authentication) {
        // 未认证（无有效Token或Token已过期）
        if (authentication == null) {
            Map<String, Object> data = new HashMap<>();
            data.put("username", null);
            return Result.fail("未登录或Token已过期");
        }

        // 获取用户名（通常是userid）
        String userId = authentication.getName(); // ユーザーID（ログインID）
        String userName = userService.getUserNameByUserId(userId); // 表示名（氏名）を取得

        // 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("username", userId);       // ユーザーID（必要なら）
        data.put("userName", userName);     // ★ 表示したいユーザー名（氏名）
        data.put("userid", userId);         // フロントエンドが userid を期待している場合
        return Result.success(data);
    }
}
