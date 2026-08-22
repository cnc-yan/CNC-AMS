package com.cnc.dms.mapper;

import com.cnc.dms.entity.Billing;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 寮費請求 Mapper
 * 対応テーブル: tbl_billing
 */
@Mapper
public interface BillingMapper {

    /**
     * IDで寮費を検索
     */
    Billing findById(@Param("id") Long id);

    /**
     * 入居履歴IDと対象年月で寮費を検索
     */
    Billing findByResidentAndMonth(@Param("residentRecordId") Long residentRecordId,
                                    @Param("billingMonth") String billingMonth);

    /**
     * 対象年月の全寮費一覧
     */
    List<Billing> findByMonth(@Param("billingMonth") String billingMonth);

    /**
     * 新規作成
     */
    int insert(Billing billing);

    /**
     * 更新
     */
    int update(Billing billing);

    /**
     * IDで削除
     */
    int deleteById(@Param("id") Long id);

    /**
     * 入居履歴IDに紐づく請求件数をカウント
     */
    Long countByResidentRecordId(@Param("residentRecordId") Long residentRecordId);
}
