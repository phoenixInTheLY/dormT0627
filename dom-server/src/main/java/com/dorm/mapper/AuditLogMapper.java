package com.dorm.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 操作ログ Mapper
 */
public interface AuditLogMapper {

    /** 操作ログ一覧 */
    List<Map<String, Object>> selectPage(@Param("operationType") String operationType,
                                          @Param("startDate") String startDate,
                                          @Param("endDate") String endDate,
                                          @Param("operator") String operator,
                                          @Param("keyword") String keyword,
                                          @Param("offset") int offset,
                                          @Param("size") int size);

    /** 絞り込み総件数 */
    long countFiltered(@Param("operationType") String operationType,
                       @Param("startDate") String startDate,
                       @Param("endDate") String endDate,
                       @Param("operator") String operator,
                       @Param("keyword") String keyword);

    /** 詳細 */
    Map<String, Object> selectById(@Param("logId") Long logId);

    /** エクスポート */
    List<Map<String, Object>> selectAll(@Param("operationType") String operationType,
                                         @Param("startDate") String startDate,
                                         @Param("endDate") String endDate,
                                         @Param("operator") String operator,
                                         @Param("keyword") String keyword);

    /** ログ登録 */
    int insert(Map<String, Object> log);
}
