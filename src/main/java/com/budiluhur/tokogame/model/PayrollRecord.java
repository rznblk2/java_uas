package com.budiluhur.tokogame.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "trx_gaji")
public class PayrollRecord {

    @Id
    @Column(name = "id_gaji", length = 20, nullable = false)
    private String id;

    @Column(name = "tanggal_bayar", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "periode_gaji", length = 25, nullable = false)
    private String salaryPeriod;

    @Column(name = "id_karyawan", length = 10, nullable = false)
    private String employeeId;

    @Column(name = "gaji_pokok", nullable = false)
    private Integer baseSalary;

    @Column(name = "tunjangan", nullable = false)
    private Integer allowance;

    @Column(name = "potongan", nullable = false)
    private Integer deduction;

    @Column(name = "total_gaji", nullable = false)
    private Integer totalSalary;

    @Column(name = "metode_bayar", length = 30, nullable = false)
    private String paymentMethod;

    @Column(name = "status_bayar", length = 20, nullable = false)
    private String paymentStatus;

    @Column(name = "keterangan", columnDefinition = "TEXT")
    private String notes;

    public PayrollRecord() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public String getSalaryPeriod() { return salaryPeriod; }
    public void setSalaryPeriod(String salaryPeriod) { this.salaryPeriod = salaryPeriod; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public Integer getBaseSalary() { return baseSalary; }
    public void setBaseSalary(Integer baseSalary) { this.baseSalary = baseSalary; }
    public Integer getAllowance() { return allowance; }
    public void setAllowance(Integer allowance) { this.allowance = allowance; }
    public Integer getDeduction() { return deduction; }
    public void setDeduction(Integer deduction) { this.deduction = deduction; }
    public Integer getTotalSalary() { return totalSalary; }
    public void setTotalSalary(Integer totalSalary) { this.totalSalary = totalSalary; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
