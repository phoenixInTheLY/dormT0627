package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 驛ｨ螻句・蟒ｺ/譖ｴ譁ｰDTO
 */
public class RoomDTO {

    @NotBlank(message = "蟇ｮID荳崎・荳ｺ遨ｺ")
    private String dormitoryId;

    @NotBlank(message = "驛ｨ螻句錐遘ｰ荳崎・荳ｺ遨ｺ")
    @Size(min = 1, max = 50, message = "驛ｨ螻句錐遘ｰ髟ｿ蠎ｦ1-50蟄礼ｬｦ")
    private String roomName;

    @NotNull(message = "髱｢遘ｯ荳崎・荳ｺ遨ｺ")
    private BigDecimal areaSqm;

    private Integer capacity;

    public String getDormitoryId() { return dormitoryId; }
    public void setDormitoryId(String dormitoryId) { this.dormitoryId = dormitoryId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public BigDecimal getAreaSqm() { return areaSqm; }
    public void setAreaSqm(BigDecimal areaSqm) { this.areaSqm = areaSqm; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
