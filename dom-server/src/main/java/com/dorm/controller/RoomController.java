package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.dto.RoomDTO;
import com.dorm.entity.vo.RoomVO;
import com.dorm.service.RoomService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

/**
 * 部屋管理コントローラー — /api/rooms および /api/dormitories/{dormitoryId}/rooms
 */
@RestController
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /** 指定寮の部屋一覧 */
    @GetMapping("/api/dormitories/{dormitoryId}/rooms")
    public Result<Map<String, Object>> listByDormitory(@PathVariable String dormitoryId) {
        return Result.success(roomService.listByDormitory(dormitoryId));
    }

    /** 部屋詳細 */
    @GetMapping("/api/rooms/{roomId}")
    public Result<RoomVO> getById(@PathVariable String roomId) {
        return Result.success(roomService.getById(roomId));
    }

    /** 部屋新規登録 */
    @PostMapping("/api/rooms")
    public Result<Map<String, String>> create(@Valid @RequestBody RoomDTO dto) {
        String roomId = roomService.create(dto);
        return Result.success(Map.of("roomId", roomId));
    }

    /** 部屋編集 */
    @PutMapping("/api/rooms/{roomId}")
    public Result<Void> update(@PathVariable String roomId,
                                @Valid @RequestBody RoomDTO dto) {
        roomService.update(roomId, dto);
        return Result.success("部屋を更新しました");
    }

    /** 部屋削除（論理削除） */
    @DeleteMapping("/api/rooms/{roomId}")
    public Result<Void> delete(@PathVariable String roomId) {
        roomService.delete(roomId);
        return Result.success("部屋を削除しました");
    }

    /** 部屋の入居履歴 */
    @GetMapping("/api/rooms/{roomId}/occupancy-history")
    public Result<List<Map<String, Object>>> getOccupancyHistory(@PathVariable String roomId) {
        return Result.success(roomService.getOccupancyHistory(roomId));
    }
}
