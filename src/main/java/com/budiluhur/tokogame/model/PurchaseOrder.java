package com.budiluhur.tokogame.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trx_pembelian")
public class PurchaseOrder {

    @Id
    @Column(name = "no_faktur_beli", length = 20, nullable = false)
    private String invoiceNumber;

    @Column(name = "tanggal_beli", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "id_supplier", length = 10)
    private String supplierId;

    @Column(name = "total_pembelian", nullable = false)
    private Integer totalAmount;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<PurchaseOrderDetail> items = new ArrayList<>();

    public PurchaseOrder() {
    }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
    public String getSupplierId() { return supplierId; }
    public void setSupplierId(String supplierId) { this.supplierId = supplierId; }
    public Integer getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Integer totalAmount) { this.totalAmount = totalAmount; }
    public List<PurchaseOrderDetail> getItems() { return items; }
    public void setItems(List<PurchaseOrderDetail> items) { this.items = items; }
}
