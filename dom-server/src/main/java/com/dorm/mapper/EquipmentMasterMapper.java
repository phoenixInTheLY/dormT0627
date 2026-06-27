package com.dorm.mapper;

import com.dorm.entity.EquipmentMaster;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 備品マスタ Mapper
 */
public interface EquipmentMasterMapper {

    List<EquipmentMaster> selectAll();

    EquipmentMaster selectById(@Param("equipmentId") String equipmentId);

    int insert(EquipmentMaster em);

    int update(EquipmentMaster em);

    int deleteById(@Param("equipmentId") String equipmentId);
}
