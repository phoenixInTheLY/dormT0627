package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * 蜈･螻・匳隶ｰDTO
 */
public class MoveInDTO {

    @NotBlank(message = "遉ｾ蜩｡ID荳崎・荳ｺ遨ｺ")
    private String employeeId;

    @NotBlank(message = "蟇ｮID荳崎・荳ｺ遨ｺ")
    private String dormitoryId;

    @NotBlank(message = "驛ｨ螻紀D荳崎・荳ｺ遨ｺ")
    private String roomId;

    @NotBlank(message = "蜈･蟇ｮ譌･荳崎・荳ｺ遨ｺ")
    private String moveInDate;  // YYYY-MM-DD

    private String expectedMoveOutDate;  // YYYY-MM-DD

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getDormitoryId() { return dormitoryId; }
    public void setDormitoryId(String dormitoryId) { this.dormitoryId = dormitoryId; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getMoveInDate() { return moveInDate; }
    public void setMoveInDate(String moveInDate) { this.moveInDate = moveInDate; }
    public String getExpectedMoveOutDate() { return expectedMoveOutDate; }
    public void setExpectedMoveOutDate(String expectedMoveOutDate) { this.expectedMoveOutDate = expectedMoveOutDate; }
}
