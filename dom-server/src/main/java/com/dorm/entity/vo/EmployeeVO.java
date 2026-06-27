package com.dorm.entity.vo;

/**
 * 遉ｾ蜩｡蛻苓｡ｨVO
 */
public class EmployeeVO {
    private String employeeId;
    private String employeeName;
    private String employeeType;
    private String employeeTypeLabel;
    private String gender;
    private String genderLabel;
    private Boolean hasFirstUseDate;
    private String firstUseDate;
    private String currentStatus;
    private String createdAt;

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getEmployeeType() { return employeeType; }
    public void setEmployeeType(String employeeType) { this.employeeType = employeeType; }
    public String getEmployeeTypeLabel() { return employeeTypeLabel; }
    public void setEmployeeTypeLabel(String employeeTypeLabel) { this.employeeTypeLabel = employeeTypeLabel; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getGenderLabel() { return genderLabel; }
    public void setGenderLabel(String genderLabel) { this.genderLabel = genderLabel; }
    public Boolean getHasFirstUseDate() { return hasFirstUseDate; }
    public void setHasFirstUseDate(Boolean hasFirstUseDate) { this.hasFirstUseDate = hasFirstUseDate; }
    public String getFirstUseDate() { return firstUseDate; }
    public void setFirstUseDate(String firstUseDate) { this.firstUseDate = firstUseDate; }
    public String getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(String currentStatus) { this.currentStatus = currentStatus; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
