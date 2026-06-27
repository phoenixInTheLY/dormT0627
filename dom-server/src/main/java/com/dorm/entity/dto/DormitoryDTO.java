package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 蟇ｮ蛻帛ｻｺ/譖ｴ譁ｰDTO
 */
public class DormitoryDTO {

    @NotBlank(message = "蟇ｮ蜷咲ｧｰ荳崎・荳ｺ遨ｺ")
    @Size(min = 1, max = 100, message = "蟇ｮ蜷咲ｧｰ髟ｿ蠎ｦ1-100蟄礼ｬｦ")
    private String dormitoryName;

    @NotBlank(message = "菴乗園荳崎・荳ｺ遨ｺ")
    @Size(min = 1, max = 255, message = "菴乗園髟ｿ蠎ｦ1-255蟄礼ｬｦ")
    private String address;

    @NotBlank(message = "髢灘叙繧贋ｸ崎・荳ｺ遨ｺ")
    private String layout;

    /** 蛻帛ｻｺ譌ｶ蠢・｡ｫ・梧峩譁ｰ譌ｶ荳堺ｼ */
    private String dormitoryType;

    @Size(max = 500, message = "蛯呵・柄蠎ｦ0-500蟄礼ｬｦ")
    private String remarks;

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
}
