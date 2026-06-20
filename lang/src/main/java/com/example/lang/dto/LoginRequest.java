package com.example.lang.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求体。
 * <p>接收前端提交的用户名和密码。</p>
 */
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
