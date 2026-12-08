package com.budiluhur.tokogame.security;

public class StaffPrincipal {
    private final String employeeId;
    private final String username;
    private final String role;

    public StaffPrincipal(String employeeId, String username, String role) {
        this.employeeId = employeeId;
        this.username = username;
        this.role = role;
    }

    public String getEmployeeId() { return employeeId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
}
