package com.dorm.service;

import com.dorm.common.Result.PageResult;

import java.util.Map;

/**
 * 入居管理サービス
 */
public interface OccupancyService {

    /** 入居履歴一覧 */
    PageResult<Map<String, Object>> list(int page, int size, String keyword, String status);

    /** 入居履歴詳細 */
    Map<String, Object> getById(String occupancyId);

    /** 入居処理 */
    Map<String, String> moveIn(Map<String, String> data);

    /** 退寮処理 */
    void moveOut(String occupancyId, Map<String, String> data);

    /** 入居重複チェック */
    Map<String, Object> checkConflict(String employeeId, String roomId);
}
