package com.budiluhur.tokogame.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "master_supplier")
public class Supplier {

    @Id
    @Column(name = "id_supplier", length = 10, nullable = false)
    private String id;

    @Column(name = "nama_supplier", length = 100, nullable = false)
    private String name;

    @Column(name = "no_hp", length = 20)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "alamat_supplier", columnDefinition = "TEXT")
    private String address;

    public Supplier() {
    }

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
