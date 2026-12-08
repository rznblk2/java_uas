package com.budiluhur.tokogame.dto;

import jakarta.validation.constraints.NotBlank;

public class SupplierRequest {
    private String id;

    @NotBlank(message = "Nama supplier wajib diisi")
    private String name;

    @NotBlank(message = "Nomor telepon supplier wajib diisi")
    private String phone;

    private String email;

    @NotBlank(message = "Alamat supplier wajib diisi")
    private String address;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
