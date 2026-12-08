package com.budiluhur.tokogame.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "trx_detail_pembelian")
public class PurchaseOrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail_beli")
    private Integer id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "no_faktur_beli", nullable = false)
    private PurchaseOrder purchaseOrder;

    @Column(name = "id_produk", length = 10, nullable = false)
    private String productId;

    @Column(name = "qty_masuk", nullable = false)
    private Integer quantityIn;

    @Column(name = "harga_beli_satuan", nullable = false)
    private Integer unitPurchasePrice;

    @Column(name = "subtotal", nullable = false)
    private Integer subtotal;

    public PurchaseOrderDetail() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public PurchaseOrder getPurchaseOrder() { return purchaseOrder; }
    public void setPurchaseOrder(PurchaseOrder purchaseOrder) { this.purchaseOrder = purchaseOrder; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public Integer getQuantityIn() { return quantityIn; }
    public void setQuantityIn(Integer quantityIn) { this.quantityIn = quantityIn; }
    public Integer getUnitPurchasePrice() { return unitPurchasePrice; }
    public void setUnitPurchasePrice(Integer unitPurchasePrice) { this.unitPurchasePrice = unitPurchasePrice; }
    public Integer getSubtotal() { return subtotal; }
    public void setSubtotal(Integer subtotal) { this.subtotal = subtotal; }
}
