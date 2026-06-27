package com.dorm.entity.vo;

/**
 * 逕ｨ謌ｷ菫｡諱ｯVO
 */
public class UserVO {

    private String userId;
    private String username;
    private String displayName;
    private String role;
    private Integer expiresIn;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Integer getExpiresIn() { return expiresIn; }
    public void setExpiresIn(Integer expiresIn) { this.expiresIn = expiresIn; }
}
