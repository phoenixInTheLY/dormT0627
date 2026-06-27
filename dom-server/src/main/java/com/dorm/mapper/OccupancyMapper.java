package com.dorm.mapper;

import com.dorm.entity.OccupancyHistory;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 入居履歴 Mapper
 */
public interface OccupancyMapper {

    /** 入居履歴一覧（ページング） */
    List<Map<String, Object>> selectPage(@Param("keyword") String keyword,
                                          @Param("status") String status,
                                          @Param("offset") int offset,
                                          @Param("size") int size);

    /** 絞り込み総件数 */
    long countFiltered(@Param("keyword") String keyword,
                       @Param("status") String status);

    /** IDで取得（JOIN付き） */
    Map<String, Object> selectById(@Param("occupancyId") String occupancyId);

    /** 新規登録 */
    int insert(OccupancyHistory history);

    /** 退寮更新 */
    int updateMoveOut(@Param("occupancyId") String occupancyId,
                      @Param("moveOutDate") String moveOutDate,
                      @Param("moveOutReason") String moveOutReason);

    /** 部屋の現在の入居者チェック */
    Map<String, Object> checkRoomOccupied(@Param("roomId") String roomId);

    /** 社員の現在の入居中チェック */
    Map<String, Object> checkEmployeeOccupied(@Param("employeeId") String employeeId);

    /** 社員の性別と入居希望寮の種別チェック */
    String checkGenderMatch(@Param("employeeId") String employeeId);

    /** 社員の初回利用日チェック */
    String checkFirstUse(@Param("employeeId") String employeeId);
}
