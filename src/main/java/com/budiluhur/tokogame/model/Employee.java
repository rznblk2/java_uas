package com.budiluhur.tokogame.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "master_karyawan")
public class Employee {

    @Id
    @Column(name = "id_karyawan", length = 10, nullable = false)
    private String id;

    @Column(name = "username", length = 50, nullable = false, unique = true)
    private String username;

    @JsonIgnore
    @Column(name = "kata_sandi", length = 255, nullable = false)
    private String password;

    @Column(name = "nama_karyawan", length = 100, nullable = false)
    private String name;

    @Column(name = "role", length = 20, nullable = false)
    private String role;

    @Column(name = "jabatan", length = 50, nullable = false)
    private String positionTitle;

    @Column(name = "no_hp", length = 20)
    private String phone;

    @Column(name = "gaji_pokok", nullable = false)
    private Integer baseSalary;

    @Column(name = "status_kerja", length = 15, nullable = false)
    private String workStatus;

    public Employee() {
    }

    public boolean hasAdminRole() {
        return "Admin".equalsIgnoreCase(role);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPositionTitle() { return positionTitle; }
    public void setPositionTitle(String positionTitle) { this.positionTitle = positionTitle; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getBaseSalary() { return baseSalary; }
    public void setBaseSalary(Integer baseSalary) { this.baseSalary = baseSalary; }
    public String getWorkStatus() { return workStatus; }
    public void setWorkStatus(String workStatus) { this.workStatus = workStatus; }
}
