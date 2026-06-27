package com.dorm.entity;

import java.time.LocalDateTime;

/**
 * 蜿冶ｾｼ螻･豁ｴ螳樔ｽ・窶・import_history陦ｨ
 */
public class ImportHistory {
    private String importId;
    private String fileName;
    private String dataType;
    private Integer totalRows;
    private Integer importedRows;
    private Integer errorRows;
    private String status;
    private String errorDetail;  // JSON string
    private String operator;
    private LocalDateTime uploadedAt;

    public String getImportId() { return importId; }
    public void setImportId(String importId) { this.importId = importId; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }
    public Integer getTotalRows() { return totalRows; }
    public void setTotalRows(Integer totalRows) { this.totalRows = totalRows; }
    public Integer getImportedRows() { return importedRows; }
    public void setImportedRows(Integer importedRows) { this.importedRows = importedRows; }
    public Integer getErrorRows() { return errorRows; }
    public void setErrorRows(Integer errorRows) { this.errorRows = errorRows; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getErrorDetail() { return errorDetail; }
    public void setErrorDetail(String errorDetail) { this.errorDetail = errorDetail; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}
