package com.dorm.entity;

import java.time.LocalDateTime;

/**
 * 蟇ｮ螳樔ｽ・窶・dormitory陦ｨ
 */
public class Dormitory {
    private String dormitoryId;
    private String dormitoryName;
    private String address;
    private String layout;
    private String dormitoryType;  // MALE/FEMALE
    private String remarks;
    private Boolean isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ---- getters & setters ----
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
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
