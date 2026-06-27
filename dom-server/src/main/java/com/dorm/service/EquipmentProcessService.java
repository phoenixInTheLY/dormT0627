package com.dorm.service;

import com.dorm.entity.dto.EquipmentProcessDTO;

import java.util.List;
import java.util.Map;

/**
 * 備品処理 サービス
 */
public interface EquipmentProcessService {

    List<Map<String, Object>> listAll();

    Map<String, Object> getById(String processId);

    String create(EquipmentProcessDTO dto);

    void update(String processId, EquipmentProcessDTO dto);

    List<Map<String, Object>> listByOccupancy(String occupancyId);
}
