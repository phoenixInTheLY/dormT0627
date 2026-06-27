package com.dorm.mapper;

import com.dorm.entity.Room;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部屋 Mapper
 */
public interface RoomMapper {

    /** 指定寮の部屋一覧 */
    List<Room> selectByDormitoryId(@Param("dormitoryId") String dormitoryId);

    /** 部屋IDで検索 */
    Room selectById(@Param("roomId") String roomId);

    /** 同一寮内の名称重複チェック（重複ありならRoomを返す） */
    Room selectByDormitoryAndName(@Param("dormitoryId") String dormitoryId,
                                  @Param("roomName") String roomName,
                                  @Param("excludeRoomId") String excludeRoomId);

    /** 部屋IDの存在チェック（論理削除含む） */
    Room selectByRoomIdAny(@Param("roomId") String roomId);

    /** 新規登録 */
    int insert(Room room);

    /** 更新 */
    int update(Room room);

    /** 論理削除 */
    int deleteById(@Param("roomId") String roomId);

    /** 部屋の入居履歴件数（削除可否判定用） */
    int countOccupancyHistory(@Param("roomId") String roomId);
}
