package com.cnc.dms.service;

import com.cnc.dms.dto.ManagerSetRequest;
import com.cnc.dms.entity.DormManager;

import java.util.List;

/**
 * 責任者管理 Service インターフェース
 * 機能F304: 責任者管理（設定・変更・解除）
 * 対応API: API-401 PUT /api/managers
 */
public interface DormManagerService {

    /**
     * IDで責任者情報を取得
     */
    DormManager findById(Long id);

    /**
     * 寮IDから現任の責任者を取得
     */
    DormManager findActiveManager(Long dormitoryId);

    /**
     * 全責任者一覧を取得
     */
    List<DormManager> findAll(Long dormitoryId, Integer status);

    /**
     * 責任者を設定・変更・解除する
     *
     * @param request 設定リクエスト
     * @return 処理後の責任者情報
     */
    DormManager setManager(ManagerSetRequest request);

    /**
     * 責任者レコードを削除する（歴任レコードのみ）
     *
     * @param id 責任者ID
     */
    void deleteManager(Long id);
}
