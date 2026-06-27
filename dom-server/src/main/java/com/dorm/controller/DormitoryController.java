package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.common.Result.PageResult;
import com.dorm.entity.dto.DormitoryDTO;
import com.dorm.entity.vo.DormitoryDetailVO;
import com.dorm.entity.vo.DormitoryListVO;
import com.dorm.service.DormitoryService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.Map;

/**
 * 寮管理コントローラー — /api/dormitories
 */
@RestController
@RequestMapping("/api/dormitories")
public class DormitoryController {

    private final DormitoryService dormitoryService;

    public DormitoryController(DormitoryService dormitoryService) {
        this.dormitoryService = dormitoryService;
    }

    /** 寮一覧 */
    @GetMapping
    public Result<PageResult<DormitoryListVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String dormitoryId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String layout,
            @RequestParam(required = false) Integer roomCount,
            @RequestParam(required = false) String keyword) {
        return Result.success(dormitoryService.list(page, size, dormitoryId, type, layout, roomCount, keyword));
    }

    /** 寮詳細 */
    @GetMapping("/{id}")
    public Result<DormitoryDetailVO> getById(@PathVariable String id) {
        return Result.success(dormitoryService.getById(id));
    }

    /** 寮新規登録 */
    @PostMapping
    public Result<Map<String, String>> create(@Valid @RequestBody DormitoryDTO dto) {
        String id = dormitoryService.create(dto);
        return Result.success(Map.of("dormitoryId", id));
    }

    /** 寮編集 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable String id, @Valid @RequestBody DormitoryDTO dto) {
        dormitoryService.update(id, dto);
        return Result.success("寮を更新しました");
    }

    /** 寮削除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        dormitoryService.delete(id);
        return Result.success("寮を削除しました");
    }

    /** 空室概要 */
    @GetMapping("/{id}/vacancy-summary")
    public Result<Map<String, Object>> vacancySummary(@PathVariable String id) {
        return Result.success(dormitoryService.getVacancySummary(id));
    }
}
