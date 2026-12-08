package com.budiluhur.tokogame.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "trx_retur")
public class ReturnClaim {

    @Id
    @Column(name = "id_retur", length = 20, nullable = false)
    private String id;

    @Column(name = "tanggal_retur", nullable = false)
    private LocalDate returnDate;

    @Column(name = "no_nota", length = 20, nullable = false)
    private String receiptNumber;

    @Column(name = "id_produk", length = 10, nullable = false)
    private String productId;

    @Column(name = "qty_retur", nullable = false)
    private Integer quantity;

    @Column(name = "alasan_retur", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "bukti_media", length = 255)
    private String mediaPath;

    @Column(name = "tipe_media", length = 15)
    private String mediaType;

    @Column(name = "jenis_penyelesaian", length = 30)
    private String resolutionType;

    @Column(name = "status_retur", length = 20)
    private String status;

    public ReturnClaim() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getMediaPath() { return mediaPath; }
    public void setMediaPath(String mediaPath) { this.mediaPath = mediaPath; }
    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }
    public String getResolutionType() { return resolutionType; }
    public void setResolutionType(String resolutionType) { this.resolutionType = resolutionType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
