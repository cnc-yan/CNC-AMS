package com.cnc.dms.controller;

import com.cnc.dms.dto.ManagerResponse;
import com.cnc.dms.dto.ManagerSetRequest;
import com.cnc.dms.dto.Result;
import com.cnc.dms.entity.DormManager;
import com.cnc.dms.service.DormManagerService;
import com.cnc.dms.util.OperationLogHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 責任者管理 Controller
 * API-401: PUT /api/managers
 * 機能F304: 責任者管理（設定・変更・解除）
 */
@RestController
@RequestMapping("/api/managers")
public class ManagerController {

    private final DormManagerService dormManagerService;
    private final OperationLogHelper logHelper;

    public ManagerController(DormManagerService dormManagerService, OperationLogHelper logHelper) {
        this.dormManagerService = dormManagerService;
        this.logHelper = logHelper;
    }

    /**
     * 責任者一覧を取得
     *
     * GET /api/managers/list?dormitoryId=&status=
     */
    @GetMapping("/list")
    public Result<List<ManagerResponse>> listManagers(
            @RequestParam(required = false) Long dormitoryId,
            @RequestParam(required = false) Integer status) {
        try {
            List<DormManager> managers = dormManagerService.findAll(dormitoryId, status);
            List<ManagerResponse> response = managers.stream()
                    .map(this::toResponse)
                    .collect(Collectors.toList());
            return Result.success(response);
        } catch (IllegalArgumentException e) {
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (Exception e) {
            return Result.fail("検索失敗", e.getMessage());
        }
    }

    /**
     * 現任の責任者情報を取得
     *
     * GET /api/managers/active?dormitoryId=1
     */
    @GetMapping("/active")
    public Result<ManagerResponse> getActiveManager(@RequestParam Long dormitoryId) {
        try {
            DormManager manager = dormManagerService.findActiveManager(dormitoryId);
            if (manager == null) {
                return Result.success(null, "現在の責任者は設定されていません");
            }
            return Result.success(toResponse(manager));
        } catch (IllegalArgumentException e) {
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (Exception e) {
            return Result.fail("検索失敗", e.getMessage());
        }
    }

    /**
     * 責任者を設定・変更・解除する
     *
     * PUT /api/managers
     * action: SET=新規設定, CHANGE=変更, RELEASE=解除
     */
    @PutMapping("")
    public Result<ManagerResponse> setManager(@RequestBody ManagerSetRequest request, HttpServletRequest httpRequest) {
        try {
            DormManager manager = dormManagerService.setManager(request);
            String desc = "責任者" + ("RELEASE".equals(request.getAction()) ? "解除" : "設定")
                    + ": dormitoryId=" + request.getDormitoryId() + ", employeeId=" + request.getEmployeeId();
            logHelper.recordSuccess("MANAGER_" + request.getAction(), "DORM_MANAGER",
                    request.getId() != null ? request.getId().toString() : null,
                    desc, null, httpRequest);
            return Result.success(toResponse(manager), "処理成功");
        } catch (IllegalArgumentException e) {
            logHelper.recordFailure("MANAGER_" + request.getAction(), "DORM_MANAGER",
                    request.getId() != null ? request.getId().toString() : null,
                    "責任者設定失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (RuntimeException e) {
            logHelper.recordFailure("MANAGER_" + request.getAction(), "DORM_MANAGER",
                    request.getId() != null ? request.getId().toString() : null,
                    "責任者設定失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("処理失敗", e.getMessage());
        } catch (Exception e) {
            return Result.fail("処理失敗", e.getMessage());
        }
    }

    /**
     * 責任者レコードを削除（歴任レコードのみ）
     *
     * DELETE /api/managers/{id}
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteManager(@PathVariable Long id, HttpServletRequest httpRequest) {
        try {
            dormManagerService.deleteManager(id);
            logHelper.recordSuccess("DELETE", "DORM_MANAGER", id.toString(),
                    "責任者削除: id=" + id, null, httpRequest);
            return Result.success("削除しました");
        } catch (IllegalArgumentException e) {
            return Result.fail("パラメータエラー", e.getMessage());
        } catch (RuntimeException e) {
            logHelper.recordFailure("DELETE", "DORM_MANAGER", id.toString(),
                    "責任者削除失敗: " + e.getMessage(), null, httpRequest);
            return Result.fail("削除失敗", e.getMessage());
        } catch (Exception e) {
            return Result.fail("削除失敗", e.getMessage());
        }
    }

    private ManagerResponse toResponse(DormManager manager) {
        if (manager == null) return null;
        return ManagerResponse.builder()
                .id(manager.getId())
                .dormitoryId(manager.getDormitoryId())
                .dormName(manager.getDormName())
                .employeeId(manager.getEmployeeId())
                .empName(manager.getEmpName())
                .empNo(manager.getEmpNo())
                .startDate(manager.getStartDate())
                .endDate(manager.getEndDate())
                .status(manager.getStatus())
                .version(manager.getVersion())
                .build();
    }
}
