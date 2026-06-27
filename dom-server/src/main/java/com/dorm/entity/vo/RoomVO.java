package com.dorm.entity.vo;

import java.math.BigDecimal;

/**
 * 驛ｨ螻儀O 窶・蜷ｫ蜈･菴冗憾諤・
 */
public class RoomVO {
    private String roomId;
    private String roomName;
    private BigDecimal areaSqm;
    private Integer capacity;
    private String dormitoryId;
    private String dormitoryName;
    private String dormitoryType;
    private String status;
    private String statusLabel;
    private OccupantVO currentOccupant;
    private String createdAt;
    private String updatedAt;

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public BigDecimal getAreaSqm() { return areaSqm; }
    public void setAreaSqm(BigDecimal areaSqm) { this.areaSqm = areaSqm; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getDormitoryId() { return dormitoryId; }
    public void setDormitoryId(String dormitoryId) { this.dormitoryId = dormitoryId; }
    public String getDormitoryName() { return dormitoryName; }
    public void setDormitoryName(String dormitoryName) { this.dormitoryName = dormitoryName; }
    public String getDormitoryType() { return dormitoryType; }
    public void setDormitoryType(String dormitoryType) { this.dormitoryType = dormitoryType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStatusLabel() { return statusLabel; }
    public void setStatusLabel(String statusLabel) { this.statusLabel = statusLabel; }
    public OccupantVO getCurrentOccupant() { return currentOccupant; }
    public void setCurrentOccupant(OccupantVO currentOccupant) { this.currentOccupant = currentOccupant; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
