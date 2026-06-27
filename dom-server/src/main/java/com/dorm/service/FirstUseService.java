package com.dorm.service;

import com.dorm.common.Result.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 初回利用日管理サービス
 */
public interface FirstUseService {

    /** 初回利用日一覧 */
    PageResult<Map<String, Object>> list(int page, int size, String keyword, Boolean warningFlag);

    /** 社員初回利用日詳細 */
    Map<String, Object> getByEmployeeId(String employeeId);

    /** 長期利用者一覧 */
    PageResult<Map<String, Object>> listLongTerm(int page, int size, int minDays);

    /** 長期利用者エクスポート */
    List<Map<String, Object>> exportLongTerm(int minDays);
}
