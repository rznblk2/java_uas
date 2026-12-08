package com.budiluhur.tokogame.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class OperationalExpenseRequest {
    private LocalDate expenseDate;

    @NotBlank(message = "Kategori biaya operasional wajib dipilih")
    private String category;

    @NotBlank(message = "Rincian biaya operasional wajib diisi")
    private String description;

    @NotNull(message = "Nominal biaya wajib diisi")
    @Min(value = 1, message = "Nominal biaya minimal Rp 1")
    private Integer amount;

    @NotBlank(message = "Metode bayar wajib dipilih")
    private String paymentMethod = "Tunai";

    private String notes;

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
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
