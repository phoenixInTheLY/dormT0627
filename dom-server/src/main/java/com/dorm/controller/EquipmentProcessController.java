package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.dto.EquipmentProcessDTO;
import com.dorm.service.EquipmentProcessService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipment-process")
public class EquipmentProcessController {

    private final EquipmentProcessService service;

    public EquipmentProcessController(EquipmentProcessService service) { this.service = service; }

    @GetMapping
    public Result<List<Map<String, Object>>> list() { return Result.success(service.listAll()); }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable String id) { return Result.success(service.getById(id)); }

    @PostMapping
    public Result<Map<String, String>> create(@Valid @RequestBody EquipmentProcessDTO dto) {
        return Result.success(Map.of("processId", service.create(dto)));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable String id, @Valid @RequestBody EquipmentProcessDTO dto) {
        service.update(id, dto);
        return Result.success("処理を更新しました");
    }

    @GetMapping("/occupancy/{occupancyId}")
    public Result<List<Map<String, Object>>> listByOccupancy(@PathVariable String occupancyId) {
        return Result.success(service.listByOccupancy(occupancyId));
    }
}
