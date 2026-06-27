package com.dorm.service;

import com.dorm.common.Result.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 操作ログサービス
 */
public interface AuditLogService {

    PageResult<Map<String, Object>> list(int page, int size, String operationType,
                                          String startDate, String endDate,
                                          String operator, String keyword);

    Map<String, Object> getById(Long logId);

    List<Map<String, Object>> export(String operationType, String startDate, String endDate,
                                      String operator, String keyword);
}
