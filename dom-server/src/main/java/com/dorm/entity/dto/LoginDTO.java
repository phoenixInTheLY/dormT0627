package com.dorm.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 逋ｻ蠖戊ｯｷ豎・TO
 */
public class LoginDTO {

    @NotBlank(message = "逕ｨ謌ｷ蜷堺ｸ崎・荳ｺ遨ｺ")
    @Size(min = 4, max = 50, message = "逕ｨ謌ｷ蜷埼柄蠎ｦ4-50蟄礼ｬｦ")
    private String username;

    @NotBlank(message = "蟇・∽ｸ崎・荳ｺ遨ｺ")
    @Size(min = 6, max = 100, message = "蟇・・柄蠎ｦ6-100蟄礼ｬｦ")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
