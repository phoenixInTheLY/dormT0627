package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 蛯吝刀蜃ｦ逅・DTO
 */
public class EquipmentProcessDTO {

    @NotBlank(message = "蜈･螻・ｱ･豁ｴID荳崎・荳ｺ遨ｺ")
    private String occupancyId;

    @NotBlank(message = "蛯吝刀ID荳崎・荳ｺ遨ｺ")
    private String equipmentId;

    @NotBlank(message = "蜃ｦ逅・婿蠑丈ｸ崎・荳ｺ遨ｺ")
    private String processType;     // DISPOSE/STORE/REUSE

    private String storageLocation; // STORE譌ｶ蠢・｡ｫ

    @NotBlank(message = "迥ｶ諤∽ｸ崎・荳ｺ遨ｺ")
    private String status;

    public String getOccupancyId() { return occupancyId; }
    public void setOccupancyId(String occupancyId) { this.occupancyId = occupancyId; }
    public String getEquipmentId() { return equipmentId; }
    public void setEquipmentId(String equipmentId) { this.equipmentId = equipmentId; }
    public String getProcessType() { return processType; }
    public void setProcessType(String processType) { this.processType = processType; }
    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
