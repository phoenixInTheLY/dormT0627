package com.dorm.entity.vo;

/**
 * 蟇ｮ蛻苓｡ｨVO
 */
public class DormitoryListVO {
    private String dormitoryId;
    private String dormitoryName;
    private String address;
    private String layout;
    private String dormitoryType;
    private String dormitoryTypeLabel;
    private Integer roomCount;
    private Integer vacancyCount;
    private String remarks;
    private String createdAt;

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
    public Integer getRoomCount() { return roomCount; }
    public void setRoomCount(Integer roomCount) { this.roomCount = roomCount; }
    public Integer getVacancyCount() { return vacancyCount; }
    public void setVacancyCount(Integer vacancyCount) { this.vacancyCount = vacancyCount; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
