package com.budiluhur.tokogame.service;

import com.budiluhur.tokogame.dto.PurchaseOrderRequest;
import com.budiluhur.tokogame.dto.SalesOrderRequest;
import com.budiluhur.tokogame.exception.BusinessValidationException;
import com.budiluhur.tokogame.exception.ResourceNotFoundException;
import com.budiluhur.tokogame.model.Customer;
import com.budiluhur.tokogame.model.Product;
import com.budiluhur.tokogame.model.PurchaseOrder;
import com.budiluhur.tokogame.model.PurchaseOrderDetail;
import com.budiluhur.tokogame.model.SalesOrder;
import com.budiluhur.tokogame.model.SalesOrderDetail;
import com.budiluhur.tokogame.repository.CustomerRepository;
import com.budiluhur.tokogame.repository.ProductRepository;
import com.budiluhur.tokogame.repository.PurchaseOrderRepository;
import com.budiluhur.tokogame.repository.SalesOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class SalesService {

    private static final DateTimeFormatter YM_FMT = DateTimeFormatter.ofPattern("yyyyMM");

    private final SalesOrderRepository salesOrderRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final CatalogService catalogService;

    public SalesService(
            SalesOrderRepository salesOrderRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            CatalogService catalogService) {
        this.salesOrderRepository = salesOrderRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.catalogService = catalogService;
    }

    public List<SalesOrder> getAllSalesOrders() {
        return salesOrderRepository.findAllByOrderBySaleDateDescReceiptNumberDesc();
    }

    public List<SalesOrder> getCustomerOrders(String customerId) {
        return salesOrderRepository.findByCustomerIdOrderBySaleDateDescReceiptNumberDesc(customerId);
    }

    public SalesOrder getOrderByReceipt(String receiptNumber) {
        return salesOrderRepository.findById(receiptNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Nota '" + receiptNumber + "' tidak ditemukan."));
    }

    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAllByOrderByPurchaseDateDescInvoiceNumberDesc();
    }

    // Validasi stok fisik dengan pessimistic lock agar transaksi tidak pernah melebihi stok (tanpa pre-order).
    @Transactional
    public SalesOrder createSalesOrder(SalesOrderRequest request) {
        String channel = (request.getChannel() == null || request.getChannel().isBlank()) ? "POS" : request.getChannel().trim();
        String prefix = "ONLINE".equalsIgnoreCase(channel) ? "INV-" : "NTA-";
        String receiptNumber = nextMonthlyCode(
                salesOrderRepository.findAll().stream().map(SalesOrder::getReceiptNumber).toList(),
                prefix
        );

        String customerId = resolveCustomerId(request);
        SalesOrder order = new SalesOrder();
        order.setReceiptNumber(receiptNumber);
        order.setSaleDate(request.getSaleDate() != null ? request.getSaleDate() : LocalDate.now());
        order.setCustomerId(customerId);
        order.setPaymentMethod(request.getPaymentMethod().trim());
        order.setChannel(channel);

        int totalPaid = 0;
        for (SalesOrderRequest.OrderItemInput itemInput : request.getItems()) {
            Product product = productRepository.findByIdForUpdate(itemInput.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produk '" + itemInput.getProductId() + "' tidak ditemukan."));

            if (itemInput.getQuantity() > product.getStock()) {
                throw new BusinessValidationException(
                        "Stok " + product.getName() + " hanya tersisa " + product.getStock()
                                + " unit. Toko LioLio.id hanya melayani ready stock tanpa pre-order."
                );
            }

            int unitPrice = product.getSellingPrice();
            int subtotal = unitPrice * itemInput.getQuantity();
            totalPaid += subtotal;

            product.setStock(product.getStock() - itemInput.getQuantity());
            productRepository.save(product);

            SalesOrderDetail detail = new SalesOrderDetail();
            detail.setSalesOrder(order);
            detail.setProductId(product.getId());
            detail.setQuantity(itemInput.getQuantity());
            detail.setSellingPrice(unitPrice);
            detail.setSubtotal(subtotal);
            order.getItems().add(detail);
        }

        order.setTotalPaid(totalPaid);
        return salesOrderRepository.save(order);
    }

    @Transactional
    public PurchaseOrder createPurchaseOrder(PurchaseOrderRequest request) {
        String invoiceNumber = nextMonthlyCode(
                purchaseOrderRepository.findAll().stream().map(PurchaseOrder::getInvoiceNumber).toList(),
                "FKT-"
        );

        PurchaseOrder po = new PurchaseOrder();
        po.setInvoiceNumber(invoiceNumber);
        po.setPurchaseDate(request.getPurchaseDate() != null ? request.getPurchaseDate() : LocalDate.now());
        po.setSupplierId(request.getSupplierId().trim());

        int total = 0;
        for (PurchaseOrderRequest.PurchaseItemInput itemInput : request.getItems()) {
            Product product = productRepository.findByIdForUpdate(itemInput.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produk '" + itemInput.getProductId() + "' tidak ditemukan."));

            int subtotal = itemInput.getQuantityIn() * itemInput.getUnitPurchasePrice();
            total += subtotal;

            product.setStock(product.getStock() + itemInput.getQuantityIn());
            product.setPurchasePrice(itemInput.getUnitPurchasePrice());
            productRepository.save(product);

            PurchaseOrderDetail detail = new PurchaseOrderDetail();
            detail.setPurchaseOrder(po);
            detail.setProductId(product.getId());
            detail.setQuantityIn(itemInput.getQuantityIn());
            detail.setUnitPurchasePrice(itemInput.getUnitPurchasePrice());
            detail.setSubtotal(subtotal);
            po.getItems().add(detail);
        }

        po.setTotalAmount(total);
        return purchaseOrderRepository.save(po);
    }

    private String resolveCustomerId(SalesOrderRequest request) {
        if (request.getCustomerId() != null && !request.getCustomerId().isBlank()) {
            return request.getCustomerId().trim();
        }
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()) {
            return "PLG-000";
        }
        if (request.getCustomerEmail() != null && !request.getCustomerEmail().isBlank()) {
            Optional<Customer> existing = customerRepository.findByEmailIgnoreCase(request.getCustomerEmail().trim());
            if (existing.isPresent()) {
                Customer c = existing.get();
                c.setName(request.getCustomerName().trim());
                if (request.getCustomerPhone() != null && !request.getCustomerPhone().isBlank()) {
                    c.setPhone(request.getCustomerPhone().trim());
                }
                if (request.getCustomerAddress() != null && !request.getCustomerAddress().isBlank()) {
                    c.setAddress(request.getCustomerAddress().trim());
                }
                customerRepository.save(c);
                return c.getId();
            }
        }
        Customer c = new Customer();
        c.setId(catalogService.generateNextId(customerRepository.findAll().stream().map(Customer::getId).toList(), "PLG-"));
        c.setName(request.getCustomerName().trim());
        c.setPhone(request.getCustomerPhone() != null ? request.getCustomerPhone().trim() : "-");
        c.setEmail(request.getCustomerEmail() != null && !request.getCustomerEmail().isBlank() ? request.getCustomerEmail().trim() : null);
        c.setPassword("pembeli123");
        c.setAddress(request.getCustomerAddress() != null ? request.getCustomerAddress().trim() : "-");
        return customerRepository.save(c).getId();
    }

    public String nextMonthlyCode(List<String> existingCodes, String prefixWithDash) {
        String ymPrefix = prefixWithDash + LocalDate.now().format(YM_FMT) + "-";
        int max = 0;
        for (String code : existingCodes) {
            if (code != null && code.startsWith(ymPrefix)) {
                String tail = code.substring(ymPrefix.length()).replaceAll("[^0-9]", "");
                if (!tail.isBlank()) {
                    max = Math.max(max, Integer.parseInt(tail));
                }
            }
        }
        return String.format("%s%03d", ymPrefix, max + 1);
    }
}
