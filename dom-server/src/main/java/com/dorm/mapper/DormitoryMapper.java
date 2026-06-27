package com.dorm.mapper;

import com.dorm.entity.Dormitory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 寮 Mapper
 */
public interface DormitoryMapper {

    Dormitory selectById(@Param("dormitoryId") String dormitoryId);

    List<Dormitory> selectAll();

    /** ページング検索 */
    List<Dormitory> selectPage(@Param("dormitoryId") String dormitoryId,
                               @Param("type") String type,
                               @Param("layout") String layout,
                               @Param("roomCount") Integer roomCount,
                               @Param("keyword") String keyword,
                               @Param("offset") int offset,
                               @Param("size") int size);

    /** 絞り込み総件数 */
    long countFiltered(@Param("dormitoryId") String dormitoryId,
                       @Param("type") String type,
                       @Param("layout") String layout,
                       @Param("roomCount") Integer roomCount,
                       @Param("keyword") String keyword);

    /** 名称+住所の重複チェック */
    Dormitory selectByNameAndAddress(@Param("dormitoryName") String name,
                                      @Param("address") String address,
                                      @Param("excludeId") String excludeId);

    /** 新規登録 */
    int insert(Dormitory dormitory);

    /** 更新 */
    int update(Dormitory dormitory);

    /** 論理削除 */
    int deleteById(@Param("dormitoryId") String dormitoryId);

    /** 寮の部屋数 */
    int countRooms(@Param("dormitoryId") String dormitoryId);

    /** 寮の空室数 */
    int countVacancies(@Param("dormitoryId") String dormitoryId);
}
