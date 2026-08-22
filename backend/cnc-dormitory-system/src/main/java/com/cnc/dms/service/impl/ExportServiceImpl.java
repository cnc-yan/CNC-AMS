package com.cnc.dms.service.impl;

import com.cnc.dms.dto.ExportQueryRequest;
import com.cnc.dms.dto.ExportResultResponse;
import com.cnc.dms.entity.Billing;
import com.cnc.dms.entity.ResidentRecord;
import com.cnc.dms.entity.Room;
import com.cnc.dms.mapper.BillingMapper;
import com.cnc.dms.mapper.ResidentRecordMapper;
import com.cnc.dms.mapper.RoomMapper;
import com.cnc.dms.service.ExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * CSVエクスポート Service 実装
 * 機能F602: 入退寮履歴・寮費・空室一覧のCSV出力
 */
@Service
public class ExportServiceImpl implements ExportService {

    private static final Logger log = LoggerFactory.getLogger(ExportServiceImpl.class);

    private final ResidentRecordMapper residentRecordMapper;
    private final BillingMapper billingMapper;
    private final RoomMapper roomMapper;

    public ExportServiceImpl(ResidentRecordMapper residentRecordMapper,
                              BillingMapper billingMapper,
                              RoomMapper roomMapper) {
        this.residentRecordMapper = residentRecordMapper;
        this.billingMapper = billingMapper;
        this.roomMapper = roomMapper;
    }

    @Override
    public ExportResultResponse exportCsv(ExportQueryRequest request) {
        if (request == null || request.getExportType() == null) {
            throw new IllegalArgumentException("出力種別は必須です");
        }

        switch (request.getExportType().toUpperCase()) {
            case "RESIDENT":
                return exportResidentRecords(request);
            case "BILLING":
                return exportBilling(request);
            case "VACANCY":
                return exportVacancy(request);
            default:
                throw new IllegalArgumentException("不明な出力種別です: " + request.getExportType());
        }
    }

    /**
     * 入退寮履歴のCSV出力
     */
    private ExportResultResponse exportResidentRecords(ExportQueryRequest request) {
        String[] headers = {
                "入居履歴ID", "社員番号", "氏名", "寮名", "部屋番号",
                "入居日", "退去予定日", "退去日", "状態", "備考"
        };

        List<ResidentRecord> records;
        if (request.getDormitoryId() != null) {
            // 特定の寮の入居履歴
            java.time.LocalDate start = java.time.LocalDate.of(2000, 1, 1);
            java.time.LocalDate end = java.time.LocalDate.of(9999, 12, 31);
            records = residentRecordMapper.findByDormitoryAndDateRange(
                    request.getDormitoryId(), start, end);
        } else {
            records = residentRecordMapper.findAll(null, null, null, null, null);
        }

        List<String[]> rows = new ArrayList<>();
        for (ResidentRecord r : records) {
            rows.add(new String[]{
                    String.valueOf(r.getId()),
                    r.getEmpNo() != null ? r.getEmpNo() : "",
                    r.getEmpName() != null ? r.getEmpName() : "",
                    r.getDormName() != null ? r.getDormName() : "",
                    r.getRoomNumber() != null ? r.getRoomNumber() : "",
                    r.getCheckinDate() != null ? r.getCheckinDate().toString() : "",
                    r.getPlannedCheckoutDate() != null ? r.getPlannedCheckoutDate().toString() : "",
                    r.getCheckoutDate() != null ? r.getCheckoutDate().toString() : "",
                    r.getIsActive() != null && r.getIsActive() == 1 ? "入居中" : "退去済",
                    r.getNotes() != null ? r.getNotes() : ""
            });
        }

        return ExportResultResponse.builder()
                .headers(headers)
                .rows(rows)
                .exportType("RESIDENT")
                .totalCount(records.size())
                .fileName("resident_records.csv")
                .build();
    }

    /**
     * 寮費データのCSV出力
     */
    private ExportResultResponse exportBilling(ExportQueryRequest request) {
        String[] headers = {
                "寮費ID", "対象年月", "氏名", "社員番号", "寮名",
                "部屋番号", "対象日数", "日額", "金額", "状態"
        };

        String month = request.getBillingMonth() != null
                ? request.getBillingMonth()
                : java.time.YearMonth.now().toString();

        List<Billing> billings = billingMapper.findByMonth(month);

        List<String[]> rows = new ArrayList<>();
        for (Billing b : billings) {
            rows.add(new String[]{
                    String.valueOf(b.getId()),
                    b.getBillingMonth() != null ? b.getBillingMonth() : "",
                    b.getEmpName() != null ? b.getEmpName() : "",
                    b.getEmpNo() != null ? b.getEmpNo() : "",
                    b.getDormName() != null ? b.getDormName() : "",
                    b.getRoomNumber() != null ? b.getRoomNumber() : "",
                    String.valueOf(b.getDaysCount() != null ? b.getDaysCount() : 0),
                    b.getDailyRate() != null ? b.getDailyRate().toString() : "0",
                    b.getAmount() != null ? b.getAmount().toString() : "0",
                    getBillingStatusText(b.getStatus())
            });
        }

        return ExportResultResponse.builder()
                .headers(headers)
                .rows(rows)
                .exportType("BILLING")
                .totalCount(billings.size())
                .fileName("billing_" + month + ".csv")
                .build();
    }

    /**
     * 空室一覧のCSV出力
     */
    private ExportResultResponse exportVacancy(ExportQueryRequest request) {
        String[] headers = {
                "部屋ID", "寮ID", "寮名", "部屋番号", "定員",
                "現在入居数", "空き人数", "日額寮費", "地域"
        };

        List<Room> rooms = roomMapper.findVacantRooms(
                request.getDormitoryId(), null, null, null);

        List<String[]> rows = new ArrayList<>();
        for (Room r : rooms) {
            int available = (r.getCapacity() != null ? r.getCapacity() : 1)
                    - (r.getCurrentOccupancy() != null ? r.getCurrentOccupancy() : 0);
            rows.add(new String[]{
                    String.valueOf(r.getId()),
                    String.valueOf(r.getDormitoryId()),
                    r.getDormName() != null ? r.getDormName() : "",
                    r.getRoomNumber() != null ? r.getRoomNumber() : "",
                    String.valueOf(r.getCapacity() != null ? r.getCapacity() : 1),
                    String.valueOf(r.getCurrentOccupancy() != null ? r.getCurrentOccupancy() : 0),
                    String.valueOf(Math.max(0, available)),
                    r.getDailyRate() != null ? r.getDailyRate().toString() : "0",
                    r.getRegion() != null ? r.getRegion() : ""
            });
        }

        return ExportResultResponse.builder()
                .headers(headers)
                .rows(rows)
                .exportType("VACANCY")
                .totalCount(rooms.size())
                .fileName("vacant_rooms.csv")
                .build();
    }

    private String getBillingStatusText(Integer status) {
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
