package com.dorm.entity.vo;

/**
 * 蜈･騾蟇ｮ隶ｰ蠖彪O
 */
public class OccupancyVO {
    private String occupancyId;
    private String employeeId;
    private String employeeName;
    private String dormitoryId;
    private String dormitoryName;
    private String roomId;
    private String roomName;
    private String moveInDate;
    private String moveOutDate;
    private String moveOutReason;
    private String firstUseDate;
    private Boolean isFirstUse;
    private String createdAt;

    public String getOccupancyId() { return occupancyId; }
    public void setOccupancyId(String occupancyId) { this.occupancyId = occupancyId; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDormitoryId() { return dormitoryId; }
    public void setDormitoryId(String dormitoryId) { this.dormitoryId = dormitoryId; }
    public String getDormitoryName() { return dormitoryName; }
    public void setDormitoryName(String dormitoryName) { this.dormitoryName = dormitoryName; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getMoveInDate() { return moveInDate; }
    public void setMoveInDate(String moveInDate) { this.moveInDate = moveInDate; }
    public String getMoveOutDate() { return moveOutDate; }
    public void setMoveOutDate(String moveOutDate) { this.moveOutDate = moveOutDate; }
    public String getMoveOutReason() { return moveOutReason; }
    public void setMoveOutReason(String moveOutReason) { this.moveOutReason = moveOutReason; }
    public String getFirstUseDate() { return firstUseDate; }
    public void setFirstUseDate(String firstUseDate) { this.firstUseDate = firstUseDate; }
    public Boolean getIsFirstUse() { return isFirstUse; }
    public void setIsFirstUse(Boolean isFirstUse) { this.isFirstUse = isFirstUse; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
