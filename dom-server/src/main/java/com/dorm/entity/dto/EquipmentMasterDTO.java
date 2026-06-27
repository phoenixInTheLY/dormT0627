package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 蛯吝刀繝槭せ繧ｿ DTO
 */
public class EquipmentMasterDTO {

    @NotBlank(message = "蛯吝刀蜷咲ｧｰ荳崎・荳ｺ遨ｺ")
    @Size(min = 1, max = 100, message = "蛯吝刀蜷咲ｧｰ髟ｿ蠎ｦ1-100蟄礼ｬｦ")
    private String equipmentName;

    @NotBlank(message = "遞ｮ蛻･荳崎・荳ｺ遨ｺ")
    @Size(min = 1, max = 50, message = "遞ｮ蛻･髟ｿ蠎ｦ1-50蟄礼ｬｦ")
    private String equipmentType;

    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }
    public String getEquipmentType() { return equipmentType; }
    public void setEquipmentType(String equipmentType) { this.equipmentType = equipmentType; }
}
