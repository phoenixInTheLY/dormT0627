package com.dorm.mapper;

import com.dorm.entity.Fee;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 寮費 Mapper
 */
public interface FeeMapper {

    /** 寮費一覧（ページング） */
    List<Map<String, Object>> selectPage(@Param("targetYm") String targetYm,
                                          @Param("employeeId") String employeeId,
                                          @Param("status") String status,
                                          @Param("offset") int offset,
                                          @Param("size") int size);

    /** 絞り込み総件数 */
    long countFiltered(@Param("targetYm") String targetYm,
                       @Param("employeeId") String employeeId,
                       @Param("status") String status);

    /** 寮費詳細 */
    Map<String, Object> selectById(@Param("feeId") String feeId);

    /** 指定年月の寮費が既に存在するか */
    int countByTargetYm(@Param("targetYm") String targetYm);

    /** 当月入居中の全社員を取得 */
    List<Map<String, Object>> selectActiveOccupants(@Param("targetYm") String targetYm);

    /** 寮費新規登録 */
    int insert(Fee fee);

    /** 確定 */
    int updateStatus(@Param("feeId") String feeId,
                     @Param("status") String status);

    /** 社員別寮費履歴 */
    List<Map<String, Object>> selectByEmployeeId(@Param("employeeId") String employeeId);

    /** エクスポート */
    List<Map<String, Object>> selectAll(@Param("targetYm") String targetYm,
                                         @Param("employeeId") String employeeId,
                                         @Param("status") String status);
}
