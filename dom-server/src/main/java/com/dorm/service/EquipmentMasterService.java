package com.dorm.service;

import com.dorm.entity.dto.EquipmentMasterDTO;
import com.dorm.entity.EquipmentMaster;

import java.util.List;

/**
 * 備品マスタ サービス
 */
public interface EquipmentMasterService {

    List<EquipmentMaster> listAll();

    EquipmentMaster getById(String equipmentId);

    String create(EquipmentMasterDTO dto);

    void update(String equipmentId, EquipmentMasterDTO dto);

    void delete(String equipmentId);
}
