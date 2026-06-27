package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 遉ｾ蜩｡蛻帛ｻｺ/譖ｴ譁ｰDTO
 */
public class EmployeeDTO {

    @NotBlank(message = "遉ｾ蜩｡ID荳崎・荳ｺ遨ｺ")
    private String employeeId;

    @NotBlank(message = "豌丞錐荳崎・荳ｺ遨ｺ")
    @Size(min = 1, max = 100, message = "豌丞錐髟ｿ蠎ｦ1-100蟄礼ｬｦ")
    private String employeeName;

    @NotBlank(message = "蛹ｺ蛻・ｸ崎・荳ｺ遨ｺ")
    private String employeeType;

    @NotBlank(message = "諤ｧ蛻･荳崎・荳ｺ遨ｺ")
    private String gender;

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getEmployeeType() { return employeeType; }
    public void setEmployeeType(String employeeType) { this.employeeType = employeeType; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
}
