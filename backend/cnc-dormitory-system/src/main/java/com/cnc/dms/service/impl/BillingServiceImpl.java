package com.cnc.dms.service.impl;

import com.cnc.dms.dto.RentCalculateRequest;
import com.cnc.dms.dto.RentCalculateResponse;
import com.cnc.dms.entity.Billing;
import com.cnc.dms.entity.ResidentRecord;
import com.cnc.dms.entity.Room;
import com.cnc.dms.mapper.BillingMapper;
import com.cnc.dms.mapper.ResidentRecordMapper;
import com.cnc.dms.mapper.RoomMapper;
import com.cnc.dms.service.BillingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 寮費計算 Service 実装
 * 業務ルール:
 *   Rule-601: 日割り計算（actual days × daily_rate）
 *   Rule-602: 再計算時は既存レコードを更新、履歴を保持
 *   Rule-603: 計算結果は履歴として保存
 */
@Service
public class BillingServiceImpl implements BillingService {

    private static final Logger log = LoggerFactory.getLogger(BillingServiceImpl.class);

    private final BillingMapper billingMapper;
    private final ResidentRecordMapper residentRecordMapper;
    private final RoomMapper roomMapper;

    public BillingServiceImpl(BillingMapper billingMapper,
                               ResidentRecordMapper residentRecordMapper,
                               RoomMapper roomMapper) {
        this.billingMapper = billingMapper;
        this.residentRecordMapper = residentRecordMapper;
        this.roomMapper = roomMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RentCalculateResponse calculateRent(RentCalculateRequest request) {
        if (request == null || request.getBillingMonth() == null) {
            throw new IllegalArgumentException("対象年月は必須です");
        }

        String billingMonth = request.getBillingMonth();
        YearMonth targetMonth = YearMonth.parse(billingMonth);
        LocalDate monthStart = targetMonth.atDay(1);
        LocalDate monthEnd = targetMonth.atEndOfMonth();

        // 計算対象の全入居履歴を取得（入退居状態に関係なく全件）
        List<ResidentRecord> activeRecords;
        if (request.getResidentRecordId() != null) {
            // 特定の入居者のみ計算
            ResidentRecord record = residentRecordMapper.findById(request.getResidentRecordId());
            if (record == null) {
                throw new RuntimeException("指定された入居履歴が存在しません");
            }
            activeRecords = List.of(record);
        } else if (request.getDormitoryId() != null) {
            // 特定の寮に所属する全入居履歴を取得（入退居状態フィルタなし）
            activeRecords = residentRecordMapper.findAllByDormitoryId(request.getDormitoryId());
        } else {
            // 全入居履歴を取得（入退居状態フィルタなし）
            activeRecords = residentRecordMapper.findAllForBilling();
        }

        if (activeRecords == null || activeRecords.isEmpty()) {
            log.warn("計算対象の入居履歴がありません: month={}", billingMonth);
            return RentCalculateResponse.builder()
                    .billingMonth(billingMonth)
                    .items(new ArrayList<>())
                    .totalCount(0)
                    .successCount(0)
                    .errorCount(0)
                    .totalAmount(BigDecimal.ZERO)
                    .build();
        }

        List<RentCalculateResponse.RentItem> items = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (ResidentRecord record : activeRecords) {
            try {
                // 対象月の入居日数を計算
                int daysCount = calculateDaysInMonth(record, monthStart, monthEnd);

                if (daysCount <= 0) {
                    continue;
                }

                // 部屋の日額寮費を取得
                Room room = roomMapper.findById(record.getRoomId());
                BigDecimal dailyRate = (room != null && room.getDailyRate() != null)
                        ? room.getDailyRate() : BigDecimal.ZERO;

                // 金額計算: daysCount × dailyRate
                BigDecimal amount = dailyRate.multiply(BigDecimal.valueOf(daysCount));

                // 既存レコードがある場合は更新、なければ新規作成
                // Rule-602: 再計算時も履歴を残す（更新）
                Billing existing = billingMapper.findByResidentAndMonth(
                        record.getId(), billingMonth);

                Billing billing;
                if (existing != null) {
                    // 再計算: 既存レコードを更新
                    existing.setDaysCount(daysCount);
                    existing.setDailyRate(dailyRate);
                    existing.setAmount(amount);
                    existing.setUpdateBy(request.getUpdateBy());
                    billingMapper.update(existing);
                    billing = existing;
                } else {
                    // 新規作成
                    billing = Billing.builder()
                            .residentRecordId(record.getId())
                            .billingMonth(billingMonth)
                            .daysCount(daysCount)
                            .dailyRate(dailyRate)
                            .amount(amount)
                            .status(1) // 計算済
                            .createBy(request.getUpdateBy())
                            .build();
                    billingMapper.insert(billing);
                }

                totalAmount = totalAmount.add(amount);
                successCount++;

                items.add(RentCalculateResponse.RentItem.builder()
                        .billingId(billing.getId())
                        .residentRecordId(record.getId())
                        .empName(record.getEmpName())
                        .empNo(record.getEmpNo())
                        .dormName(record.getDormName())
                        .roomNumber(record.getRoomNumber())
                        .daysCount(daysCount)
                        .dailyRate(dailyRate)
                        .amount(amount)
                        .status("計算済")
                        .build());

            } catch (Exception e) {
                log.error("寮費計算エラー: recordId={}, error={}", record.getId(), e.getMessage());
                errorCount++;
                items.add(RentCalculateResponse.RentItem.builder()
                        .residentRecordId(record.getId())
                        .empName(record.getEmpName())
                        .message("計算エラー: " + e.getMessage())
                        .status("エラー")
                        .build());
            }
        }

        log.info("寮費計算完了: month={}, success={}, error={}, totalAmount={}",
                billingMonth, successCount, errorCount, totalAmount);

        return RentCalculateResponse.builder()
                .billingMonth(billingMonth)
                .items(items)
                .totalCount(activeRecords.size())
                .successCount(successCount)
                .errorCount(errorCount)
                .totalAmount(totalAmount)
                .build();
    }

    @Override
    public RentCalculateResponse getBillingList(String billingMonth) {
        List<Billing> billings = billingMapper.findByMonth(billingMonth);

        List<RentCalculateResponse.RentItem> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Billing b : billings) {
            totalAmount = totalAmount.add(b.getAmount() != null ? b.getAmount() : BigDecimal.ZERO);
            items.add(RentCalculateResponse.RentItem.builder()
                    .billingId(b.getId())
                    .residentRecordId(b.getResidentRecordId())
                    .empName(b.getEmpName())
                    .empNo(b.getEmpNo())
                    .dormName(b.getDormName())
                    .roomNumber(b.getRoomNumber())
                    .daysCount(b.getDaysCount())
                    .dailyRate(b.getDailyRate())
                    .amount(b.getAmount())
                    .status(getStatusText(b.getStatus()))
                    .build());
        }

        return RentCalculateResponse.builder()
                .billingMonth(billingMonth)
                .items(items)
                .totalCount(billings.size())
                .successCount(billings.size())
                .errorCount(0)
                .totalAmount(totalAmount)
                .build();
    }

    @Override
    public int deleteBilling(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("請求IDは必須です");
        }

        Billing existing = billingMapper.findById(id);
        if (existing == null) {
            throw new RuntimeException("請求データが存在しません");
        }

        return billingMapper.deleteById(id);
    }

    /**
     * 対象月の入居日数を計算する
     * Rule-601: 日割り計算
     */
    private int calculateDaysInMonth(ResidentRecord record, LocalDate monthStart, LocalDate monthEnd) {
        LocalDate checkin = record.getCheckinDate();
        LocalDate checkout = record.getCheckoutDate();

        // 入居開始日と対象月の遅い方
        LocalDate effectiveStart = checkin.isAfter(monthStart) ? checkin : monthStart;
        // 退去日と対象月の早い方（退去日がNULLの場合は月末）
        LocalDate effectiveEnd = (checkout != null && checkout.isBefore(monthEnd))
                ? checkout : monthEnd;

        if (effectiveStart.isAfter(effectiveEnd)) {
            return 0;
        }

        return (int) ChronoUnit.DAYS.between(effectiveStart, effectiveEnd) + 1;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "不明";
        switch (status) {
            case 0: return "未計算";
            case 1: return "計算済";
            case 2: return "確認済";
            case 3: return "確定";
            default: return "不明";
        }
    }
}
