package com.dorm.mapper;

import com.dorm.entity.EquipmentProcess;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 備品処理 Mapper
 */
public interface EquipmentProcessMapper {

    List<EquipmentProcess> selectAll();

    EquipmentProcess selectById(@Param("processId") String processId);

    int insert(EquipmentProcess ep);

    int update(EquipmentProcess ep);

    List<EquipmentProcess> selectByOccupancyId(@Param("occupancyId") String occupancyId);

    int countByEquipmentId(@Param("equipmentId") String equipmentId);
}
