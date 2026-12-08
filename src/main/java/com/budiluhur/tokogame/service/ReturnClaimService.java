package com.budiluhur.tokogame.service;

import com.budiluhur.tokogame.exception.BusinessValidationException;
import com.budiluhur.tokogame.exception.ResourceNotFoundException;
import com.budiluhur.tokogame.model.ReturnClaim;
import com.budiluhur.tokogame.model.SalesOrder;
import com.budiluhur.tokogame.model.SalesOrderDetail;
import com.budiluhur.tokogame.repository.ReturnClaimRepository;
import com.budiluhur.tokogame.repository.SalesOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ReturnClaimService {

    private static final Set<String> IMAGE_EXTS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final Set<String> VIDEO_EXTS = Set.of("mp4", "webm", "mov", "ogg");

    private final ReturnClaimRepository returnClaimRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final SalesService salesService;

    public ReturnClaimService(
            ReturnClaimRepository returnClaimRepository,
            SalesOrderRepository salesOrderRepository,
            SalesService salesService) {
        this.returnClaimRepository = returnClaimRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.salesService = salesService;
    }

    public List<ReturnClaim> getAllReturns(String status) {
        if (status != null && !status.isBlank() && !"SEMUA".equalsIgnoreCase(status)) {
            return returnClaimRepository.findByStatusOrderByReturnDateDescIdDesc(status.trim());
        }
        return returnClaimRepository.findAllByOrderByReturnDateDescIdDesc();
    }

    public ReturnClaim submitReturn(
            String receiptNumber,
            String productId,
            Integer quantity,
            String reason,
            String resolutionType,
            String status,
            LocalDate returnDate,
            MultipartFile mediaFile,
            boolean mediaRequired) {

        SalesOrder order = salesOrderRepository.findById(receiptNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Nota penjualan '" + receiptNumber + "' tidak ditemukan."));

        int boughtQty = order.getItems().stream()
                .filter(i -> i.getProductId().equalsIgnoreCase(productId))
                .mapToInt(SalesOrderDetail::getQuantity)
                .sum();
        if (boughtQty <= 0) {
            throw new BusinessValidationException("Produk '" + productId + "' tidak terdaftar pada nota '" + receiptNumber + "'.");
        }
        if (quantity == null || quantity <= 0 || quantity > boughtQty) {
            throw new BusinessValidationException("Jumlah unit retur harus antara 1 sampai " + boughtQty + " unit sesuai nota.");
        }

        String returnId = salesService.nextMonthlyCode(
                returnClaimRepository.findAll().stream().map(ReturnClaim::getId).toList(),
                "RTR-"
        );

        String[] storedMedia = storeMediaFile(mediaFile, returnId);
        if (mediaRequired && storedMedia == null) {
            throw new BusinessValidationException("Wajib melampirkan foto atau video bukti kendala produk.");
        }

        ReturnClaim claim = new ReturnClaim();
        claim.setId(returnId);
        claim.setReturnDate(returnDate != null ? returnDate : LocalDate.now());
        claim.setReceiptNumber(order.getReceiptNumber());
        claim.setProductId(productId.trim());
        claim.setQuantity(quantity);
        claim.setReason(reason.trim());
        if (storedMedia != null) {
            claim.setMediaPath(storedMedia[0]);
            claim.setMediaType(storedMedia[1]);
        }
        claim.setResolutionType((resolutionType == null || resolutionType.isBlank()) ? "Tukar Unit Baru" : resolutionType.trim());
        claim.setStatus((status == null || status.isBlank()) ? "Diproses" : status.trim());
        return returnClaimRepository.save(claim);
    }

    public ReturnClaim updateReturnStatus(String id, String status) {
        ReturnClaim claim = returnClaimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Data retur '" + id + "' tidak ditemukan."));
        claim.setStatus(status.trim());
        return returnClaimRepository.save(claim);
    }

    public File getUploadDirectory() {
        String custom = System.getenv("TOKOGAME_UPLOAD_DIR");
        File dir = (custom != null && !custom.isBlank())
                ? new File(custom)
                : new File(System.getProperty("user.home"), ".liolio-tokogame/uploads/retur");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    private String[] storeMediaFile(MultipartFile file, String returnId) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String original = file.getOriginalFilename();
        if (original == null || original.isBlank()) {
            return null;
        }
        String cleanName = new File(original).getName();
        int dot = cleanName.lastIndexOf('.');
        String ext = (dot >= 0 && dot < cleanName.length() - 1)
                ? cleanName.substring(dot + 1).toLowerCase(Locale.ROOT)
                : "";

        String mediaType;
        if (IMAGE_EXTS.contains(ext)) {
            mediaType = "FOTO";
        } else if (VIDEO_EXTS.contains(ext)) {
            mediaType = "VIDEO";
        } else {
            throw new BusinessValidationException("Format bukti tidak didukung. Unggah foto (JPG, PNG, WEBP) atau video (MP4, WEBM, MOV).");
        }

        String safeName = returnId.replaceAll("[^A-Za-z0-9_-]", "") + "_" + System.currentTimeMillis() + "." + ext;
        File destination = new File(getUploadDirectory(), safeName);
        try {
            Files.copy(file.getInputStream(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessValidationException("Gagal menyimpan file bukti retur: " + e.getMessage());
        }
        return new String[]{"api/returns/media/" + safeName, mediaType};
    }
}
