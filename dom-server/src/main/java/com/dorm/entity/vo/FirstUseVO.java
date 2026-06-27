package com.dorm.entity.vo;

/**
 * 蛻晏屓蛻ｩ逕ｨ譌･VO
 */
public class FirstUseVO {
    private String employeeId;
    private String employeeName;
    private String employeeType;
    private String employeeTypeLabel;
    private String firstUseDate;
    private Integer totalUseDays;
    private Boolean warningFlag;
    private String currentStatus;
    private String currentDormitory;
    private String currentRoom;

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getEmployeeType() { return employeeType; }
    public void setEmployeeType(String employeeType) { this.employeeType = employeeType; }
    public String getEmployeeTypeLabel() { return employeeTypeLabel; }
    public void setEmployeeTypeLabel(String employeeTypeLabel) { this.employeeTypeLabel = employeeTypeLabel; }
    public String getFirstUseDate() { return firstUseDate; }
    public void setFirstUseDate(String firstUseDate) { this.firstUseDate = firstUseDate; }
    public Integer getTotalUseDays() { return totalUseDays; }
    public void setTotalUseDays(Integer totalUseDays) { this.totalUseDays = totalUseDays; }
    public Boolean getWarningFlag() { return warningFlag; }
    public void setWarningFlag(Boolean warningFlag) { this.warningFlag = warningFlag; }
    public String getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(String currentStatus) { this.currentStatus = currentStatus; }
    public String getCurrentDormitory() { return currentDormitory; }
    public void setCurrentDormitory(String currentDormitory) { this.currentDormitory = currentDormitory; }
    public String getCurrentRoom() { return currentRoom; }
    public void setCurrentRoom(String currentRoom) { this.currentRoom = currentRoom; }
}
