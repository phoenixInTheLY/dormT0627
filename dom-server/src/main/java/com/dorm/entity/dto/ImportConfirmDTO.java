package com.dorm.entity.dto;

import java.util.List;

/**
 * 蟇ｼ蜈･遑ｮ隶､DTO 窶・霍ｳ霑・漠隸ｯ陦・
 */
public class ImportConfirmDTO {

    private Boolean skipErrors;
    private List<Integer> errorRowNumbers;

    public Boolean getSkipErrors() { return skipErrors; }
    public void setSkipErrors(Boolean skipErrors) { this.skipErrors = skipErrors; }
    public List<Integer> getErrorRowNumbers() { return errorRowNumbers; }
    public void setErrorRowNumbers(List<Integer> errorRowNumbers) { this.errorRowNumbers = errorRowNumbers; }
}
