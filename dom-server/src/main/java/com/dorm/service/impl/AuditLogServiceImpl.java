package com.dorm.service.impl;

import com.dorm.common.Result.PageResult;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.AuditLogMapper;
import com.dorm.service.AuditLogService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogMapper auditLogMapper;

    public AuditLogServiceImpl(AuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    @Override
    public PageResult<Map<String, Object>> list(int page, int size, String operationType,
                                                 String startDate, String endDate,
                                                 String operator, String keyword) {
        int offset = (page - 1) * size;
        List<Map<String, Object>> items = auditLogMapper.selectPage(
            operationType, startDate, endDate, operator, keyword, offset, size);
        long total = auditLogMapper.countFiltered(
            operationType, startDate, endDate, operator, keyword);
        return new PageResult<>(total, items);
    }

    @Override
    public Map<String, Object> getById(Long logId) {
        Map<String, Object> detail = auditLogMapper.selectById(logId);
        if (detail == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        return detail;
    }

    @Override
    public List<Map<String, Object>> export(String operationType, String startDate, String endDate,
                                             String operator, String keyword) {
        return auditLogMapper.selectAll(operationType, startDate, endDate, operator, keyword);
    }
}
