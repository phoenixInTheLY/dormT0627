package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 驥咲ｽｮ蟇・．TO
 */
public class ResetPasswordDTO {

    @NotBlank(message = "逕ｨ謌ｷID荳崎・荳ｺ遨ｺ")
    private String userId;

    @NotBlank(message = "譁ｰ蟇・∽ｸ崎・荳ｺ遨ｺ")
    @Size(min = 6, max = 100, message = "蟇・・柄蠎ｦ6-100蟄礼ｬｦ")
    private String newPassword;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
