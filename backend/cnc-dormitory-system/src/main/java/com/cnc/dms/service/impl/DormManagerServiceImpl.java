package com.cnc.dms.service.impl;

import com.cnc.dms.dto.ManagerSetRequest;
import com.cnc.dms.entity.DormManager;
import com.cnc.dms.entity.Dormitory;
import com.cnc.dms.entity.Employee;
import com.cnc.dms.mapper.DormManagerMapper;
import com.cnc.dms.mapper.DormitoryMapper;
import com.cnc.dms.mapper.EmployeeMapper;
import com.cnc.dms.service.DormManagerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 責任者管理 Service 実装
 * 業務ルール: Rule-301（責任者設定）, Rule-302（責任者変更）, Rule-303（責任者解除）
 */
@Service
public class DormManagerServiceImpl implements DormManagerService {

    private static final Logger log = LoggerFactory.getLogger(DormManagerServiceImpl.class);

    private final DormManagerMapper dormManagerMapper;
    private final DormitoryMapper dormitoryMapper;
    private final EmployeeMapper employeeMapper;

    public DormManagerServiceImpl(DormManagerMapper dormManagerMapper,
                                   DormitoryMapper dormitoryMapper,
                                   EmployeeMapper employeeMapper) {
        this.dormManagerMapper = dormManagerMapper;
        this.dormitoryMapper = dormitoryMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public DormManager findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("責任者IDは必須です");
        }
        return dormManagerMapper.findById(id);
    }

    @Override
    public DormManager findActiveManager(Long dormitoryId) {
        if (dormitoryId == null) {
            throw new IllegalArgumentException("寮IDは必須です");
        }
        return dormManagerMapper.findActiveByDormitoryId(dormitoryId);
    }

    @Override
    public List<DormManager> findAll(Long dormitoryId, Integer status) {
        return dormManagerMapper.findAll(dormitoryId, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DormManager setManager(ManagerSetRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("リクエスト情報は必須です");
        }

        String action = request.getAction();
        if (action == null || action.isBlank()) {
            action = "SET";
        }

        switch (action.toUpperCase()) {
            case "SET":
                return handleSet(request);
            case "CHANGE":
                return handleChange(request);
            case "RELEASE":
                return handleRelease(request);
            default:
                throw new IllegalArgumentException("不明な操作種別です: " + action);
        }
    }

    /**
     * 責任者設定（新規アサイン）
     * Rule-301: 同一期間に1寮あたり責任者は1名まで
     */
    private DormManager handleSet(ManagerSetRequest request) {
        // パラメータチェック
        if (request.getDormitoryId() == null) {
            throw new IllegalArgumentException("寮IDは必須です");
        }
        if (request.getEmployeeId() == null) {
            throw new IllegalArgumentException("社員IDは必須です");
        }
        if (request.getStartDate() == null) {
            request.setStartDate(LocalDate.now());
        }

        // 寮存在確認
        Dormitory dormitory = dormitoryMapper.findById(request.getDormitoryId());
        if (dormitory == null) {
            throw new RuntimeException("指定された寮が存在しません");
        }

        // 社員存在確認
        Employee employee = employeeMapper.findById(request.getEmployeeId());
        if (employee == null) {
            throw new RuntimeException("指定された社員が存在しません");
        }

        // 重複チェック: 同一期間に既存の責任者がいないか
        List<DormManager> overlaps = dormManagerMapper.findOverlapManagers(
                request.getDormitoryId(),
                request.getStartDate().toString(),
                request.getEndDate() != null ? request.getEndDate().toString() : null,
                null);
        if (!overlaps.isEmpty()) {
            throw new RuntimeException(
                    "同じ期間に既に責任者が設定されています（ID=" + overlaps.get(0).getId()
                    + ", 氏名=" + overlaps.get(0).getEmpName() + "）");
        }

        DormManager manager = DormManager.builder()
                .dormitoryId(request.getDormitoryId())
                .employeeId(request.getEmployeeId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(1)
                .createBy(request.getUpdateBy())
                .build();

        int rows = dormManagerMapper.insert(manager);
        if (rows == 0) {
            throw new RuntimeException("責任者設定に失敗しました");
        }

        log.info("責任者設定完了: dormitoryId={}, employeeId={}, startDate={}",
                request.getDormitoryId(), request.getEmployeeId(), request.getStartDate());
        return dormManagerMapper.findById(manager.getId());
    }

    /**
     * 責任者変更（別の社員に変更）
     * Rule-302: 責任者変更時は現任を終了し、新任を登録
     */
    @Transactional(rollbackFor = Exception.class)
    private DormManager handleChange(ManagerSetRequest request) {
        if (request.getId() == null) {
            throw new IllegalArgumentException("変更対象の責任者IDは必須です");
        }
        if (request.getEmployeeId() == null) {
            throw new IllegalArgumentException("新しい社員IDは必須です");
        }

        // 現任の責任者を取得
        DormManager current = dormManagerMapper.findById(request.getId());
        if (current == null) {
            throw new RuntimeException("指定された責任者が存在しません");
        }

        // 社員存在確認
        Employee employee = employeeMapper.findById(request.getEmployeeId());
        if (employee == null) {
            throw new RuntimeException("指定された社員が存在しません");
        }

        // 現任の責任者を終了
        LocalDate endDate = request.getStartDate() != null
                ? request.getStartDate() : LocalDate.now();
        current.setEndDate(endDate);
        current.setUpdateBy(request.getUpdateBy());
        dormManagerMapper.update(current);

        // 新任の責任者を登録
        DormManager newManager = DormManager.builder()
                .dormitoryId(current.getDormitoryId())
                .employeeId(request.getEmployeeId())
                .startDate(endDate)
                .endDate(null)
                .status(1)
                .createBy(request.getUpdateBy())
                .build();

        int rows = dormManagerMapper.insert(newManager);
        if (rows == 0) {
            throw new RuntimeException("責任者変更に失敗しました");
        }

        log.info("責任者変更完了: managerId={}, newEmployeeId={}", request.getId(), request.getEmployeeId());
        return dormManagerMapper.findById(newManager.getId());
    }

    /**
     * 責任者解除（責任者を終了）
     * Rule-303: 解除時はend_dateを設定しstatus=0とする
     */
    private DormManager handleRelease(ManagerSetRequest request) {
        if (request.getId() == null) {
            throw new IllegalArgumentException("解除対象の責任者IDは必須です");
        }

        DormManager manager = dormManagerMapper.findById(request.getId());
        if (manager == null) {
            throw new RuntimeException("指定された責任者が存在しません");
        }

        if (request.getVersion() == null) {
            throw new IllegalArgumentException("バージョン情報は必須です");
        }

        manager.setEndDate(request.getEndDate() != null ? request.getEndDate() : LocalDate.now());
        manager.setStatus(0);
        manager.setVersion(request.getVersion());
        manager.setUpdateBy(request.getUpdateBy());

        int rows = dormManagerMapper.update(manager);
        if (rows == 0) {
            throw new RuntimeException("責任者解除に失敗しました（楽観ロック競合）");
        }

        log.info("責任者解除完了: managerId={}, endDate={}", request.getId(), manager.getEndDate());
        return dormManagerMapper.findById(manager.getId());
    }

    @Override
    public void deleteManager(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("責任者IDは必須です");
        }

        DormManager manager = dormManagerMapper.findById(id);
        if (manager == null) {
            throw new RuntimeException("指定された責任者が存在しません");
        }

        // 現任（status=1）の責任者は削除不可
        if (manager.getStatus() != null && manager.getStatus() == 1) {
            throw new RuntimeException("現任の責任者は削除できません。先に解除してください。");
        }

        int rows = dormManagerMapper.deleteById(id);
        if (rows == 0) {
            throw new RuntimeException("責任者削除に失敗しました");
        }

        log.info("責任者削除完了: managerId={}, dormitoryId={}, empName={}",
                id, manager.getDormitoryId(), manager.getEmpName());
    }
}
