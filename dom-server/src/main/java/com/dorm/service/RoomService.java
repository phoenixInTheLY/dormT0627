package com.dorm.service;

import com.dorm.common.Result.PageResult;
import com.dorm.entity.dto.RoomDTO;
import com.dorm.entity.vo.RoomVO;

import java.util.List;
import java.util.Map;

/**
 * 部屋管理サービス
 */
public interface RoomService {

    /** 指定寮の部屋一覧（リアルタイム状態付き） */
    Map<String, Object> listByDormitory(String dormitoryId);

    /** 部屋詳細 */
    RoomVO getById(String roomId);

    /** 部屋新規登録 */
    String create(RoomDTO dto);

    /** 部屋編集 */
    void update(String roomId, RoomDTO dto);

    /** 部屋削除（論理削除、入居履歴チェック付き） */
    void delete(String roomId);

    /** 部屋の入居履歴一覧 */
    List<Map<String, Object>> getOccupancyHistory(String roomId);
}
