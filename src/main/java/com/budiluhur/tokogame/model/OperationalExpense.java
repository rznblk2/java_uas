package com.budiluhur.tokogame.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "trx_operasional")
public class OperationalExpense {

    @Id
    @Column(name = "id_operasional", length = 20, nullable = false)
    private String id;

    @Column(name = "tanggal_biaya", nullable = false)
    private LocalDate expenseDate;

    @Column(name = "kategori_biaya", length = 40, nullable = false)
    private String category;

    @Column(name = "deskripsi_biaya", length = 150, nullable = false)
    private String description;

    @Column(name = "nominal", nullable = false)
    private Integer amount;

    @Column(name = "metode_bayar", length = 30, nullable = false)
    private String paymentMethod;

    @Column(name = "id_karyawan", length = 10)
    private String employeeId;

    @Column(name = "keterangan", columnDefinition = "TEXT")
    private String notes;

    public OperationalExpense() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getAmount() { return amount; }
    public void setAmount(Integer amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
