package com.dorm.service.impl;

import com.dorm.common.Result.PageResult;
import com.dorm.entity.Fee;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.FeeMapper;
import com.dorm.service.FeeService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 寮費管理サービス実装
 */
@Service
public class FeeServiceImpl implements FeeService {

    private final FeeMapper feeMapper;
    private static final BigDecimal DEFAULT_UNIT_PRICE = new BigDecimal("200");

    public FeeServiceImpl(FeeMapper feeMapper) {
        this.feeMapper = feeMapper;
    }

    @Override
    public PageResult<Map<String, Object>> list(int page, int size, String targetYm, String employeeId, String status) {
        int offset = (page - 1) * size;
        List<Map<String, Object>> items = feeMapper.selectPage(targetYm, employeeId, status, offset, size);
        long total = feeMapper.countFiltered(targetYm, employeeId, status);
        return new PageResult<>(total, items);
    }

    @Override
    public Map<String, Object> getById(String feeId) {
        Map<String, Object> detail = feeMapper.selectById(feeId);
        if (detail == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return detail;
    }

    @Override
    public void generate(String targetYearMonth) {
        // 既に生成済みかチェック
        if (feeMapper.countByTargetYm(targetYearMonth) > 0) {
            throw new BusinessException(ErrorCode.FEE_ALREADY_GENERATED);
        }

        YearMonth ym = YearMonth.parse(targetYearMonth,
            java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));
        int daysInMonth = ym.lengthOfMonth();

        // 当月入居中の社員
        List<Map<String, Object>> occupants = feeMapper.selectActiveOccupants(targetYearMonth);
        for (Map<String, Object> occ : occupants) {
            String occupancyId = (String) occ.get("occupancyId");
            String employeeId  = (String) occ.get("employeeId");
            BigDecimal areaSqm = occ.get("areaSqm") != null
                ? new BigDecimal(occ.get("areaSqm").toString()) : BigDecimal.ZERO;
            LocalDate moveInDate = occ.get("moveInDate") != null
                ? LocalDate.parse(occ.get("moveInDate").toString().substring(0, 10))
                : ym.atDay(1);
            LocalDate moveOutDate = occ.get("moveOutDate") != null
                ? LocalDate.parse(occ.get("moveOutDate").toString().substring(0, 10))
                : null;

            // 入居日数の計算
            LocalDate monthStart = ym.atDay(1);
            LocalDate monthEnd = ym.atEndOfMonth();
            LocalDate effectiveStart = moveInDate.isAfter(monthStart) ? moveInDate : monthStart;
            LocalDate effectiveEnd = (moveOutDate != null && moveOutDate.isBefore(monthEnd)) ? moveOutDate : monthEnd;
            long stayDays = ChronoUnit.DAYS.between(effectiveStart, effectiveEnd) + 1;
            if (stayDays < 1) stayDays = 1;

            // 金額計算: areaSqm × unitPrice × stayDays
            BigDecimal amount = areaSqm.multiply(DEFAULT_UNIT_PRICE)
                .multiply(BigDecimal.valueOf(stayDays))
                .setScale(0, RoundingMode.HALF_UP);

            Fee fee = new Fee();
            fee.setFeeId("F" + targetYearMonth + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase());
            fee.setEmployeeId(employeeId);
            fee.setOccupancyId(occupancyId);
            fee.setTargetYm(targetYearMonth);
            fee.setAreaSqm(areaSqm);
            fee.setStayDays((int) stayDays);
            fee.setUnitPrice(DEFAULT_UNIT_PRICE);
            fee.setCalculatedAmount(amount);
            fee.setStatus("DRAFT");

            feeMapper.insert(fee);
        }
    }

    @Override
    public void confirm(String feeId) {
        Map<String, Object> fee = feeMapper.selectById(feeId);
        if (fee == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        if (!"DRAFT".equals(fee.get("status"))) {
            throw new BusinessException(ErrorCode.FEE_NOT_DRAFT);
        }
        feeMapper.updateStatus(feeId, "CONFIRMED");
    }

    @Override
    public void unconfirm(String feeId) {
        Map<String, Object> fee = feeMapper.selectById(feeId);
        if (fee == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        feeMapper.updateStatus(feeId, "DRAFT");
    }

    @Override
    public List<Map<String, Object>> getEmployeeHistory(String employeeId) {
        return feeMapper.selectByEmployeeId(employeeId);
    }

    @Override
    public List<Map<String, Object>> export(String targetYm, String employeeId, String status) {
        return feeMapper.selectAll(targetYm, employeeId, status);
    }
}
