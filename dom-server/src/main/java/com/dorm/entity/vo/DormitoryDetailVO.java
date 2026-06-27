package com.dorm.entity.vo;

import java.util.List;

/**
 * 蟇ｮ隸ｦ扈・O
 */
public class DormitoryDetailVO {
    private String dormitoryId;
    private String dormitoryName;
    private String address;
    private String layout;
    private String dormitoryType;
    private String dormitoryTypeLabel;
    private String remarks;
    private List<RoomVO> rooms;
    private String createdAt;
    private String updatedAt;

    public String getDormitoryId() { return dormitoryId; }
    public void setDormitoryId(String dormitoryId) { this.dormitoryId = dormitoryId; }
    public String getDormitoryName() { return dormitoryName; }
    public void setDormitoryName(String dormitoryName) { this.dormitoryName = dormitoryName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getLayout() { return layout; }
    public void setLayout(String layout) { this.layout = layout; }
    public String getDormitoryType() { return dormitoryType; }
    public void setDormitoryType(String dormitoryType) { this.dormitoryType = dormitoryType; }
    public String getDormitoryTypeLabel() { return dormitoryTypeLabel; }
    public void setDormitoryTypeLabel(String dormitoryTypeLabel) { this.dormitoryTypeLabel = dormitoryTypeLabel; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public List<RoomVO> getRooms() { return rooms; }
    public void setRooms(List<RoomVO> rooms) { this.rooms = rooms; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
