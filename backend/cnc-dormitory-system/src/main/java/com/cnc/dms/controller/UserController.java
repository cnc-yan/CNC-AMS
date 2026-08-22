package com.cnc.dms.controller;

import com.cnc.dms.dto.PageResponse;
import com.cnc.dms.dto.Result;
import com.cnc.dms.entity.User;
import com.cnc.dms.service.UserService;
import com.cnc.dms.util.OperationLogHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * ユーザー管理 Controller
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final OperationLogHelper logHelper;

    public UserController(UserService userService, OperationLogHelper logHelper) {
        this.userService = userService;
        this.logHelper = logHelper;
    }

    /**
     * 条件付きページング検索
     *
     * GET /api/user/list?pageNum=1&pageSize=10&userid=
     */
    @GetMapping("/list")
    public Result<PageResponse<User>> listUsers(
            @RequestParam(required = false) String userid,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageResponse<User> page = userService.listUsers(userid, pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.fail("検索失敗", e.getMessage());
        }
    }

    /**
     * 単一ユーザー取得
     *
     * GET /api/user?user_id=xxx
     */
    @GetMapping("")
    public Result<User> getUser(@RequestParam("user_id") String userId) {
        try {
            User user = userService.findById(userId);
            if (user == null) {
                return Result.fail("ユーザーが存在しません");
            }
            return Result.success(user);
        } catch (IllegalArgumentException e) {
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (Exception e) {
            return Result.fail("検索失敗", e.getMessage());
        }
    }

    /**
     * 新規作成
     *
     * POST /api/user
     */
    @PostMapping("")
    public Result<String> createUser(@RequestBody User user, HttpServletRequest httpRequest) {
        try {
            if (user.getUserid() == null || user.getUserid().isBlank()) {
                return Result.fail("ユーザーIDは必須です");
            }
            User existing = userService.findById(user.getUserid());
            if (existing != null) {
                return Result.fail("ユーザーIDが既に存在します");
            }
            int rows = userService.createUser(user);
            if (rows > 0) {
                logHelper.recordSuccess("CREATE", "USER", user.getUserid(),
                        "ユーザー作成: " + user.getUserName(), null, httpRequest);
                return Result.success("成功", "ユーザー作成成功");
            }
            return Result.fail("ユーザー作成失敗");
        } catch (IllegalArgumentException e) {
            logHelper.recordFailure("CREATE", "USER", user.getUserid(),
                    "ユーザー作成失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (RuntimeException e) {
            logHelper.recordFailure("CREATE", "USER", user.getUserid(),
                    "ユーザー作成失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("作成失敗", e.getMessage());
        } catch (Exception e) {
            return Result.fail("作成失敗", e.getMessage());
        }
    }

    /**
     * 更新
     *
     * PUT /api/user/update
     */
    @PutMapping("/update")
    public Result<String> updateUser(@RequestBody User user, HttpServletRequest httpRequest) {
        try {
            if (user.getUserid() == null || user.getUserid().isBlank()) {
                return Result.fail("ユーザーIDは必須です");
            }
            int rows = userService.updateUser(user);
            if (rows > 0) {
                logHelper.recordSuccess("UPDATE", "USER", user.getUserid(),
                        "ユーザー更新: " + user.getUserName(), null, httpRequest);
                return Result.success("成功", "ユーザー更新成功");
            }
            return Result.fail("ユーザー更新失敗");
        } catch (IllegalArgumentException e) {
            logHelper.recordFailure("UPDATE", "USER", user.getUserid(),
                    "ユーザー更新失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (RuntimeException e) {
            logHelper.recordFailure("UPDATE", "USER", user.getUserid(),
                    "ユーザー更新失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("更新失敗", e.getMessage());
        } catch (Exception e) {
            return Result.fail("更新失敗", e.getMessage());
        }
    }

    /**
     * 削除
     *
     * DELETE /api/user?user_id=xxx
     */
    @DeleteMapping("")
    public Result<String> deleteUser(@RequestParam("user_id") String userId, HttpServletRequest httpRequest) {
        try {
            int rows = userService.deleteUser(userId);
            if (rows > 0) {
                logHelper.recordSuccess("DELETE", "USER", userId,
                        "ユーザー削除: " + userId, null, httpRequest);
                return Result.success("成功", "ユーザー削除成功");
            }
            return Result.fail("ユーザー削除失敗");
        } catch (IllegalArgumentException e) {
            logHelper.recordFailure("DELETE", "USER", userId,
                    "ユーザー削除失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (RuntimeException e) {
            logHelper.recordFailure("DELETE", "USER", userId,
                    "ユーザー削除失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("削除失敗", e.getMessage());
        } catch (Exception e) {
            return Result.fail("削除失敗", e.getMessage());
        }
    }
}
