package com.cnc.dms.mapper;

import com.cnc.dms.entity.DormManager;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 責任者 Mapper
 * 対応テーブル: tbl_dorm_manager
 */
@Mapper
public interface DormManagerMapper {

    /**
     * IDで責任者を検索
     */
    DormManager findById(@Param("id") Long id);

    /**
     * 寮IDから現任の責任者を取得
     */
    DormManager findActiveByDormitoryId(@Param("dormitoryId") Long dormitoryId);

    /**
     * 社員IDから責任者履歴を取得
     */
    List<DormManager> findByEmployeeId(@Param("employeeId") Long employeeId);

    /**
     * 指定期間に重複する責任者レコードを検索
     */
    List<DormManager> findOverlapManagers(@Param("dormitoryId") Long dormitoryId,
                                           @Param("startDate") String startDate,
                                           @Param("endDate") String endDate,
                                           @Param("excludeId") Long excludeId);

    /**
     * 全責任者一覧（寮・社員情報付き）
     */
    List<DormManager> findAll(@Param("dormitoryId") Long dormitoryId,
                               @Param("status") Integer status);

    /**
     * 新規作成
     */
    int insert(DormManager dormManager);

    /**
     * 更新
     */
    int update(DormManager dormManager);

    /**
     * IDで削除
     */
    int deleteById(@Param("id") Long id);
}
