package com.dorm.service.impl;

import com.dorm.common.Result.PageResult;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.FirstUseMapper;
import com.dorm.service.FirstUseService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 初回利用日管理サービス実装
 */
@Service
public class FirstUseServiceImpl implements FirstUseService {

    private final FirstUseMapper firstUseMapper;

    public FirstUseServiceImpl(FirstUseMapper firstUseMapper) {
        this.firstUseMapper = firstUseMapper;
    }

    @Override
    public PageResult<Map<String, Object>> list(int page, int size, String keyword, Boolean warningFlag) {
        int offset = (page - 1) * size;
        List<Map<String, Object>> items = firstUseMapper.selectPage(keyword, warningFlag, offset, size);
        long total = firstUseMapper.countFiltered(keyword, warningFlag);
        return new PageResult<>(total, items);
    }

    @Override
    public Map<String, Object> getByEmployeeId(String employeeId) {
        Map<String, Object> detail = firstUseMapper.selectByEmployeeId(employeeId);
        if (detail == null) {
            throw new BusinessException(ErrorCode.EMPLOYEE_NOT_FOUND);
        }
        return detail;
    }

    @Override
    public PageResult<Map<String, Object>> listLongTerm(int page, int size, int minDays) {
        int offset = (page - 1) * size;
        List<Map<String, Object>> items = firstUseMapper.selectLongTerm(minDays, offset, size);
        long total = firstUseMapper.countLongTerm(minDays);
        return new PageResult<>(total, items);
    }

    @Override
    public List<Map<String, Object>> exportLongTerm(int minDays) {
        return firstUseMapper.selectLongTermAll(minDays);
    }
}
