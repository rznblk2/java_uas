package com.budiluhur.tokogame.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank(message = "Username atau email wajib diisi")
    private String username;

    @NotBlank(message = "Kata sandi wajib diisi")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
