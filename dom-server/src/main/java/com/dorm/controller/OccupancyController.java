package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.common.Result.PageResult;
import com.dorm.service.OccupancyService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 入居管理コントローラー — /api/occupancy
 */
@RestController
@RequestMapping("/api/occupancy")
public class OccupancyController {

    private final OccupancyService occupancyService;

    public OccupancyController(OccupancyService occupancyService) {
        this.occupancyService = occupancyService;
    }

    /** 入居履歴一覧 */
    @GetMapping
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return Result.success(occupancyService.list(page, size, keyword, status));
    }

    /** 入居履歴詳細 */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable String id) {
        return Result.success(occupancyService.getById(id));
    }

    /** 入居 */
    @PostMapping("/move-in")
    public Result<Map<String, String>> moveIn(@RequestBody Map<String, String> data) {
        return Result.success(occupancyService.moveIn(data));
    }

    /** 退寮 */
    @PostMapping("/{id}/move-out")
    public Result<Void> moveOut(@PathVariable String id, @RequestBody Map<String, String> data) {
        occupancyService.moveOut(id, data);
        return Result.success("退寮しました");
    }

    /** 入居重複チェック */
    @GetMapping("/check-conflict")
    public Result<Map<String, Object>> checkConflict(
            @RequestParam String employeeId,
            @RequestParam String roomId) {
        return Result.success(occupancyService.checkConflict(employeeId, roomId));
    }
}
