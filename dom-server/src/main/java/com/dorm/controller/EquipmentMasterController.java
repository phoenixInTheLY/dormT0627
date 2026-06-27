package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.EquipmentMaster;
import com.dorm.entity.dto.EquipmentMasterDTO;
import com.dorm.service.EquipmentMasterService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipment-master")
public class EquipmentMasterController {

    private final EquipmentMasterService service;

    public EquipmentMasterController(EquipmentMasterService service) { this.service = service; }

    @GetMapping
    public Result<List<EquipmentMaster>> list() { return Result.success(service.listAll()); }

    @GetMapping("/{id}")
    public Result<EquipmentMaster> getById(@PathVariable String id) { return Result.success(service.getById(id)); }

    @PostMapping
    public Result<Map<String, String>> create(@Valid @RequestBody EquipmentMasterDTO dto) {
        return Result.success(Map.of("equipmentId", service.create(dto)));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable String id, @Valid @RequestBody EquipmentMasterDTO dto) {
        service.update(id, dto);
        return Result.success("備品を更新しました");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        service.delete(id);
        return Result.success("備品を削除しました");
    }
}
