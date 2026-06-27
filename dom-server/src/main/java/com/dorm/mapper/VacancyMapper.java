package com.dorm.mapper;

import com.dorm.entity.Dormitory;
import com.dorm.entity.Room;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 空室管理 Mapper
 */
public interface VacancyMapper {

    /** 条件付きで寮一覧を取得 */
    List<Dormitory> selectDormitories(@Param("gender") String gender,
                                      @Param("area") String area);

    /** 指定寮の全 room を取得（論理削除除く） */
    List<Room> selectRoomsByDormitory(@Param("dormitoryId") String dormitoryId);

    /** 指定 room の現在の入居者情報（move_out_date IS NULL） */
    Map<String, Object> selectCurrentOccupant(@Param("roomId") String roomId);

    /** 全空室数（全体） */
    int countTotalVacancies();

    /** 性別別空室数 */
    int countVacanciesByType(@Param("dormitoryType") String dormitoryType);

    /** 全部屋数（論理削除除く） */
    int countTotalRoomsInAll();

    /** 性別別部屋数 */
    int countRoomsByType(@Param("dormitoryType") String dormitoryType);
}
