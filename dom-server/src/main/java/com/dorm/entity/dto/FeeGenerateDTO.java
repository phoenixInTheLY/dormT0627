package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 蟇ｮ雍ｹ逕滓・DTO
 */
public class FeeGenerateDTO {

    @NotBlank(message = "蟇ｾ雎｡蟷ｴ譛井ｸ崎・荳ｺ遨ｺ")
    private String targetYearMonth;  // YYYYMM

    private String[] employeeIds;    // 遨ｺ=蜈ｨ蜩｡逕滓・

    public String getTargetYearMonth() { return targetYearMonth; }
    public void setTargetYearMonth(String targetYearMonth) { this.targetYearMonth = targetYearMonth; }
    public String[] getEmployeeIds() { return employeeIds; }
    public void setEmployeeIds(String[] employeeIds) { this.employeeIds = employeeIds; }
}
