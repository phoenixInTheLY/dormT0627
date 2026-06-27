package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 騾蟇ｮ逋ｻ隶ｰDTO
 */
public class MoveOutDTO {

    @NotBlank(message = "騾蟇ｮ譌･荳崎・荳ｺ遨ｺ")
    private String moveOutDate;  // YYYY-MM-DD

    @Size(max = 255, message = "騾蟇ｮ逅・罰髟ｿ蠎ｦ0-255蟄礼ｬｦ")
    private String moveOutReason;

    public String getMoveOutDate() { return moveOutDate; }
    public void setMoveOutDate(String moveOutDate) { this.moveOutDate = moveOutDate; }
    public String getMoveOutReason() { return moveOutReason; }
    public void setMoveOutReason(String moveOutReason) { this.moveOutReason = moveOutReason; }
}
