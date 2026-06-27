package com.dorm.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 蟇ｮ雋ｻ螳樔ｽ・窶・fee陦ｨ
 */
public class Fee {
    private String feeId;
    private String employeeId;
    private String occupancyId;
    private String targetYm;
    private BigDecimal calculatedAmount;
    private BigDecimal areaSqm;
    private Integer stayDays;
    private BigDecimal unitPrice;
    private String status;     // DRAFT/CONFIRMED
    private Boolean isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getFeeId() { return feeId; }
    public void setFeeId(String feeId) { this.feeId = feeId; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getOccupancyId() { return occupancyId; }
    public void setOccupancyId(String occupancyId) { this.occupancyId = occupancyId; }
    public String getTargetYm() { return targetYm; }
    public void setTargetYm(String targetYm) { this.targetYm = targetYm; }
    public BigDecimal getCalculatedAmount() { return calculatedAmount; }
    public void setCalculatedAmount(BigDecimal calculatedAmount) { this.calculatedAmount = calculatedAmount; }
    public BigDecimal getAreaSqm() { return areaSqm; }
    public void setAreaSqm(BigDecimal areaSqm) { this.areaSqm = areaSqm; }
    public Integer getStayDays() { return stayDays; }
    public void setStayDays(Integer stayDays) { this.stayDays = stayDays; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
