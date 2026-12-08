package com.budiluhur.tokogame.controller;

import com.budiluhur.tokogame.dto.CustomerRequest;
import com.budiluhur.tokogame.dto.SalesOrderRequest;
import com.budiluhur.tokogame.model.Customer;
import com.budiluhur.tokogame.model.Product;
import com.budiluhur.tokogame.model.ReturnClaim;
import com.budiluhur.tokogame.model.SalesOrder;
import com.budiluhur.tokogame.service.CatalogService;
import com.budiluhur.tokogame.service.ReturnClaimService;
import com.budiluhur.tokogame.service.SalesService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class StorefrontController {

    private final CatalogService catalogService;
    private final SalesService salesService;
    private final ReturnClaimService returnClaimService;

    @org.springframework.beans.factory.annotation.Autowired
    private com.budiluhur.tokogame.repository.CategoryRepository categoryRepository;

    public StorefrontController(
            CatalogService catalogService,
            SalesService salesService,
            ReturnClaimService returnClaimService) {
        this.catalogService = catalogService;
        this.salesService = salesService;
        this.returnClaimService = returnClaimService;
    }

    @GetMapping("/categories")
    public List<com.budiluhur.tokogame.model.Category> getCategories() {
        return categoryRepository.findAllByOrderByIdAsc();
    }

    @GetMapping("/products")
    public List<Product> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String conditionStatus,
            @RequestParam(required = false) String sortBy) {
        return catalogService.getProducts(keyword, category, platform, conditionStatus, sortBy);
    }

    @GetMapping("/products/{id}")
    public Product getProductById(@PathVariable String id) {
        return catalogService.getProductById(id);
    }

    @PostMapping("/store/checkout")
    public ResponseEntity<SalesOrder> checkoutOnline(@Valid @RequestBody SalesOrderRequest request) {
        request.setChannel("ONLINE");
        SalesOrder created = salesService.createSalesOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/store/orders")
    public List<SalesOrder> getBuyerOrders(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) List<String> receipts) {
        if (customerId != null && !customerId.isBlank()) {
            return salesService.getCustomerOrders(customerId.trim());
        }
        if (receipts != null && !receipts.isEmpty()) {
            return salesService.getAllSalesOrders().stream()
                    .filter(o -> receipts.contains(o.getReceiptNumber()))
                    .toList();
        }
        return List.of();
    }

    @GetMapping("/store/returns")
    public List<ReturnClaim> getBuyerReturns(@RequestParam(required = false) String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return List.of();
        }
        List<String> customerReceipts = salesService.getCustomerOrders(customerId.trim()).stream()
                .map(SalesOrder::getReceiptNumber)
                .toList();
        if (customerReceipts.isEmpty()) {
            return List.of();
        }
        return returnClaimService.getAllReturns(null).stream()
                .filter(r -> customerReceipts.contains(r.getReceiptNumber()))
                .toList();
    }

    @PostMapping("/store/returns")
    public ResponseEntity<ReturnClaim> submitBuyerReturn(
            @RequestParam String receiptNumber,
            @RequestParam String productId,
            @RequestParam Integer quantity,
            @RequestParam String reason,
            @RequestParam(defaultValue = "Tukar Unit Baru") String resolutionType,
            @RequestParam("mediaFile") MultipartFile mediaFile) {
        ReturnClaim created = returnClaimService.submitReturn(
                receiptNumber, productId, quantity, reason, resolutionType, "Diproses", LocalDate.now(), mediaFile, true
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/store/customers/{id}")
    public Customer updateProfile(@PathVariable String id, @Valid @RequestBody CustomerRequest request) {
        return catalogService.saveCustomer(id, request);
    }

    @GetMapping("/products/media/{filename:.+}")
    public ResponseEntity<org.springframework.core.io.Resource> getProductMedia(@PathVariable String filename) {
        try {
            java.nio.file.Path file = java.nio.file.Paths.get("uploads", "products").resolve(filename).normalize();
            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }
            String contentType = java.nio.file.Files.probeContentType(file);
            if (contentType == null) contentType = "image/png";
            return ResponseEntity.ok()
                    .header(org.springframework.http.HttpHeaders.CONTENT_TYPE, contentType)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
