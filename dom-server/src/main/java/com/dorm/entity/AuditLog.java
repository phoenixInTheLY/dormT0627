package com.dorm.entity;

import java.time.LocalDateTime;

/**
 * 謫堺ｽ懊Ο繧ｰ螳樔ｽ・窶・audit_log陦ｨ
 */
public class AuditLog {
    private Long logId;
    private String operationType;  // OCCUPANCY/FEE/EQUIPMENT
    private String action;         // MOVE_IN/MOVE_OUT/CONFIRM/...
    private String targetId;
    private String targetDesc;
    private String operator;
    private String ipAddress;
    private String requestId;
    private String beforeData;     // JSON string
    private String afterData;      // JSON string
    private LocalDateTime createdAt;

    public Long getLogId() { return logId; }
    public void setLogId(Long logId) { this.logId = logId; }
    public String getOperationType() { return operationType; }
    public void setOperationType(String operationType) { this.operationType = operationType; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public String getTargetDesc() { return targetDesc; }
    public void setTargetDesc(String targetDesc) { this.targetDesc = targetDesc; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getBeforeData() { return beforeData; }
    public void setBeforeData(String beforeData) { this.beforeData = beforeData; }
    public String getAfterData() { return afterData; }
    public void setAfterData(String afterData) { this.afterData = afterData; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
