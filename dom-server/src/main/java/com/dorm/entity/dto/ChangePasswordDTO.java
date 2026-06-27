package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 菫ｮ謾ｹ蟇・．TO
 */
public class ChangePasswordDTO {

    @NotBlank(message = "譌ｧ蟇・∽ｸ崎・荳ｺ遨ｺ")
    private String oldPassword;

    @NotBlank(message = "譁ｰ蟇・∽ｸ崎・荳ｺ遨ｺ")
    @Size(min = 6, max = 100, message = "蟇・・柄蠎ｦ6-100蟄礼ｬｦ")
    private String newPassword;

    @NotBlank(message = "遑ｮ隶､蟇・∽ｸ崎・荳ｺ遨ｺ")
    private String confirmPassword;

    public String getOldPassword() { return oldPassword; }
    public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
