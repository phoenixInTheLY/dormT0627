package com.dorm.service;

import com.dorm.common.Result.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 寮費管理サービス
 */
public interface FeeService {

    /** 寮費一覧 */
    PageResult<Map<String, Object>> list(int page, int size, String targetYm, String employeeId, String status);

    /** 寮費詳細 */
    Map<String, Object> getById(String feeId);

    /** 寮費生成 */
    void generate(String targetYearMonth);

    /** 確定 */
    void confirm(String feeId);

    /** 確定取消 */
    void unconfirm(String feeId);

    /** 社員別寮費履歴 */
    List<Map<String, Object>> getEmployeeHistory(String employeeId);

    /** エクスポート */
    List<Map<String, Object>> export(String targetYm, String employeeId, String status);
}
