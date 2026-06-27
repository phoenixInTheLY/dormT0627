package com.dorm.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 初回利用日 Mapper
 */
public interface FirstUseMapper {

    /** 初回利用日一覧（ページング） */
    List<Map<String, Object>> selectPage(@Param("keyword") String keyword,
                                          @Param("warningFlag") Boolean warningFlag,
                                          @Param("offset") int offset,
                                          @Param("size") int size);

    /** 絞り込み総件数 */
    long countFiltered(@Param("keyword") String keyword,
                       @Param("warningFlag") Boolean warningFlag);

    /** 社員の初回利用日詳細 */
    Map<String, Object> selectByEmployeeId(@Param("employeeId") String employeeId);

    /** 長期利用者一覧 */
    List<Map<String, Object>> selectLongTerm(@Param("minDays") int minDays,
                                              @Param("offset") int offset,
                                              @Param("size") int size);

    /** 長期利用者総件数 */
    long countLongTerm(@Param("minDays") int minDays);

    /** 長期利用者全件エクスポート用 */
    List<Map<String, Object>> selectLongTermAll(@Param("minDays") int minDays);
}
