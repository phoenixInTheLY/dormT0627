package com.dorm.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 蜈･螻・ｱ･豁ｴ螳樔ｽ・窶・occupancy_history陦ｨ
 */
public class OccupancyHistory {
    private String occupancyId;
    private String employeeId;
    private String dormitoryId;
    private String roomId;
    private LocalDate moveInDate;
    private LocalDate moveOutDate;
    private String moveOutReason;
    private LocalDate firstUseDate;
    private Boolean isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getOccupancyId() { return occupancyId; }
    public void setOccupancyId(String occupancyId) { this.occupancyId = occupancyId; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getDormitoryId() { return dormitoryId; }
    public void setDormitoryId(String dormitoryId) { this.dormitoryId = dormitoryId; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public LocalDate getMoveInDate() { return moveInDate; }
    public void setMoveInDate(LocalDate moveInDate) { this.moveInDate = moveInDate; }
    public LocalDate getMoveOutDate() { return moveOutDate; }
    public void setMoveOutDate(LocalDate moveOutDate) { this.moveOutDate = moveOutDate; }
    public String getMoveOutReason() { return moveOutReason; }
    public void setMoveOutReason(String moveOutReason) { this.moveOutReason = moveOutReason; }
    public LocalDate getFirstUseDate() { return firstUseDate; }
    public void setFirstUseDate(LocalDate firstUseDate) { this.firstUseDate = firstUseDate; }
    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
