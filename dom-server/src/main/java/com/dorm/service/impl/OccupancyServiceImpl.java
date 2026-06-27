package com.dorm.service.impl;

import com.dorm.common.Result.PageResult;
import com.dorm.entity.OccupancyHistory;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.OccupancyMapper;
import com.dorm.service.OccupancyService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 入居管理サービス実装
 */
@Service
public class OccupancyServiceImpl implements OccupancyService {

    private final OccupancyMapper occupancyMapper;

    public OccupancyServiceImpl(OccupancyMapper occupancyMapper) {
        this.occupancyMapper = occupancyMapper;
    }

    @Override
    public PageResult<Map<String, Object>> list(int page, int size, String keyword, String status) {
        int offset = (page - 1) * size;
        List<Map<String, Object>> items = occupancyMapper.selectPage(keyword, status, offset, size);
        long total = occupancyMapper.countFiltered(keyword, status);
        return new PageResult<>(total, items);
    }

    @Override
    public Map<String, Object> getById(String occupancyId) {
        Map<String, Object> detail = occupancyMapper.selectById(occupancyId);
        if (detail == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return detail;
    }

    @Override
    public Map<String, String> moveIn(Map<String, String> data) {
        String employeeId = data.get("employeeId");
        String dormitoryId = data.get("dormitoryId");
        String roomId = data.get("roomId");

        // 部屋の空室チェック
        Map<String, Object> roomOcc = occupancyMapper.checkRoomOccupied(roomId);
        if (roomOcc != null && !roomOcc.isEmpty()) {
            throw new BusinessException(ErrorCode.ROOM_CONFLICT);
        }

        // 社員の現在入居中チェック
        Map<String, Object> empOcc = occupancyMapper.checkEmployeeOccupied(employeeId);
        if (empOcc != null && !empOcc.isEmpty()) {
            throw new BusinessException(ErrorCode.EMPLOYEE_CONFLICT);
        }

        // 初回利用日
        String firstUseDate = occupancyMapper.checkFirstUse(employeeId);

        String occupancyId = "OCH" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        OccupancyHistory history = new OccupancyHistory();
        history.setOccupancyId(occupancyId);
        history.setEmployeeId(employeeId);
        history.setDormitoryId(dormitoryId);
        history.setRoomId(roomId);
        history.setMoveInDate(LocalDate.now());
        if (firstUseDate != null) {
            history.setFirstUseDate(LocalDate.parse(firstUseDate));
        } else {
            history.setFirstUseDate(LocalDate.now());
        }

        occupancyMapper.insert(history);

        return Map.of("occupancyId", occupancyId);
    }

    @Override
    public void moveOut(String occupancyId, Map<String, String> data) {
        Map<String, Object> detail = occupancyMapper.selectById(occupancyId);
        if (detail == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        if (detail.get("moveOutDate") != null) {
            throw new BusinessException(ErrorCode.MOVE_OUT_DATE_INVALID);
        }

        String moveOutDate = data.getOrDefault("moveOutDate", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        String moveOutReason = data.getOrDefault("moveOutReason", "");

        occupancyMapper.updateMoveOut(occupancyId, moveOutDate, moveOutReason);
    }

    @Override
    public Map<String, Object> checkConflict(String employeeId, String roomId) {
        Map<String, Object> roomOcc = occupancyMapper.checkRoomOccupied(roomId);
        Map<String, Object> empOcc = occupancyMapper.checkEmployeeOccupied(employeeId);
        return Map.of(
            "roomConflict", roomOcc != null && !roomOcc.isEmpty(),
            "employeeConflict", empOcc != null && !empOcc.isEmpty()
        );
    }
}
