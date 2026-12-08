package com.budiluhur.tokogame.service;

import com.budiluhur.tokogame.dto.CustomerRequest;
import com.budiluhur.tokogame.dto.ProductRequest;
import com.budiluhur.tokogame.dto.SupplierRequest;
import com.budiluhur.tokogame.exception.BusinessValidationException;
import com.budiluhur.tokogame.exception.ResourceNotFoundException;
import com.budiluhur.tokogame.model.Customer;
import com.budiluhur.tokogame.model.Product;
import com.budiluhur.tokogame.model.Supplier;
import com.budiluhur.tokogame.repository.CustomerRepository;
import com.budiluhur.tokogame.repository.ProductRepository;
import com.budiluhur.tokogame.repository.SupplierRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class CatalogService {

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;

    public CatalogService(
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.supplierRepository = supplierRepository;
    }

    public List<Product> getProducts(String keyword, String category, String platform, String conditionStatus, String sortBy) {
        List<Product> all = productRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        for (Product p : all) {
            Long sold = productRepository.sumSoldQuantityByProductId(p.getId());
            p.setSoldCount(sold == null ? 0L : sold);
        }

        List<Product> filtered = all.stream()
                .filter(p -> keyword == null || keyword.isBlank()
                        || p.getId().toLowerCase(Locale.ROOT).contains(keyword.trim().toLowerCase(Locale.ROOT))
                        || p.getName().toLowerCase(Locale.ROOT).contains(keyword.trim().toLowerCase(Locale.ROOT))
                        || (p.getPlatform() != null && p.getPlatform().toLowerCase(Locale.ROOT).contains(keyword.trim().toLowerCase(Locale.ROOT)))
                        || (p.getCategory() != null && p.getCategory().toLowerCase(Locale.ROOT).contains(keyword.trim().toLowerCase(Locale.ROOT))))
                .filter(p -> category == null || category.isBlank() || "SEMUA".equalsIgnoreCase(category)
                        || category.equalsIgnoreCase(p.getCategory()))
                .filter(p -> platform == null || platform.isBlank() || "SEMUA".equalsIgnoreCase(platform)
                        || platform.equalsIgnoreCase(p.getPlatform()))
                .filter(p -> conditionStatus == null || conditionStatus.isBlank() || "SEMUA".equalsIgnoreCase(conditionStatus)
                        || conditionStatus.equalsIgnoreCase(p.getConditionStatus()))
                .toList();

        if ("terlaris".equalsIgnoreCase(sortBy)) {
            return filtered.stream()
                    .sorted(Comparator.comparing(Product::getSoldCount).reversed().thenComparing(Product::getId))
                    .toList();
        }
        if ("termurah".equalsIgnoreCase(sortBy)) {
            return filtered.stream()
                    .sorted(Comparator.comparing(Product::getSellingPrice))
                    .toList();
        }
        if ("termahal".equalsIgnoreCase(sortBy)) {
            return filtered.stream()
                    .sorted(Comparator.comparing(Product::getSellingPrice).reversed())
                    .toList();
        }
        return filtered;
    }

    public Product getProductById(String id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan ID '" + id + "' tidak ditemukan."));
        Long sold = productRepository.sumSoldQuantityByProductId(p.getId());
        p.setSoldCount(sold == null ? 0L : sold);
        return p;
    }

    public Product createProduct(ProductRequest request) {
        Product p = new Product();
        String nextId = (request.getId() != null && !request.getId().isBlank())
                ? request.getId().trim()
                : generateNextId(productRepository.findAll().stream().map(Product::getId).toList(), "PRD-");
        p.setId(nextId);
        applyProductFields(p, request);
        return productRepository.save(p);
    }

    public Product updateProduct(String id, ProductRequest request) {
        Product existing = getProductById(id);
        applyProductFields(existing, request);
        return productRepository.save(existing);
    }

    public void deleteProduct(String id) {
        Product existing = getProductById(id);
        productRepository.delete(existing);
    }

    public List<Customer> getCustomers(String keyword, boolean includeWalkIn) {
        List<Customer> base = includeWalkIn
                ? customerRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                : customerRepository.findByIdNotOrderByIdAsc("PLG-000");
        if (keyword == null || keyword.isBlank()) {
            return base;
        }
        String kw = keyword.trim().toLowerCase(Locale.ROOT);
        return base.stream()
                .filter(c -> c.getId().toLowerCase(Locale.ROOT).contains(kw)
                        || c.getName().toLowerCase(Locale.ROOT).contains(kw)
                        || (c.getPhone() != null && c.getPhone().toLowerCase(Locale.ROOT).contains(kw))
                        || (c.getEmail() != null && c.getEmail().toLowerCase(Locale.ROOT).contains(kw)))
                .toList();
    }

    public Customer saveCustomer(String editId, CustomerRequest request) {
        Customer c;
        if (editId == null || editId.isBlank()) {
            c = new Customer();
            String nextId = generateNextId(customerRepository.findAll().stream().map(Customer::getId).toList(), "PLG-");
            c.setId(nextId);
            c.setPassword((request.getPassword() == null || request.getPassword().isBlank()) ? "pembeli123" : request.getPassword());
        } else {
            c = customerRepository.findById(editId)
                    .orElseThrow(() -> new ResourceNotFoundException("Pelanggan '" + editId + "' tidak ditemukan."));
        }
        c.setName(request.getName().trim());
        c.setPhone(request.getPhone().trim());
        c.setEmail((request.getEmail() == null || request.getEmail().isBlank()) ? null : request.getEmail().trim());
        c.setAddress(request.getAddress().trim());
        return customerRepository.save(c);
    }

    public void deleteCustomer(String id) {
        if ("PLG-000".equalsIgnoreCase(id)) {
            throw new BusinessValidationException("Pelanggan Walk-in bawaan sistem tidak dapat dihapus.");
        }
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pelanggan '" + id + "' tidak ditemukan."));
        customerRepository.delete(c);
    }

    public List<Supplier> getSuppliers(String keyword) {
        List<Supplier> all = supplierRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        if (keyword == null || keyword.isBlank()) {
            return all;
        }
        String kw = keyword.trim().toLowerCase(Locale.ROOT);
        return all.stream()
                .filter(s -> s.getId().toLowerCase(Locale.ROOT).contains(kw)
                        || s.getName().toLowerCase(Locale.ROOT).contains(kw)
                        || (s.getPhone() != null && s.getPhone().toLowerCase(Locale.ROOT).contains(kw)))
                .toList();
    }

    public Supplier saveSupplier(String editId, SupplierRequest request) {
        Supplier s;
        if (editId == null || editId.isBlank()) {
            s = new Supplier();
            s.setId(generateNextId(supplierRepository.findAll().stream().map(Supplier::getId).toList(), "SUP-"));
        } else {
            s = supplierRepository.findById(editId)
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier '" + editId + "' tidak ditemukan."));
        }
        s.setName(request.getName().trim());
        s.setPhone(request.getPhone().trim());
        s.setEmail((request.getEmail() == null || request.getEmail().isBlank()) ? null : request.getEmail().trim());
        s.setAddress(request.getAddress().trim());
        return supplierRepository.save(s);
    }

    public void deleteSupplier(String id) {
        Supplier s = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier '" + id + "' tidak ditemukan."));
        supplierRepository.delete(s);
    }

    private void applyProductFields(Product p, ProductRequest req) {
        p.setName(req.getName().trim());
        p.setCategory(req.getCategory().trim());
        p.setPlatform(req.getPlatform().trim());
        p.setConditionStatus(req.getConditionStatus().trim());
        p.setSellingPrice(req.getSellingPrice());
        p.setPurchasePrice(req.getPurchasePrice());
        p.setStock(req.getStock());
        p.setDescription(req.getDescription());
    }

    public String generateNextId(List<String> existingIds, String prefix) {
        int max = 0;
        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix)) {
                String digits = id.substring(prefix.length()).replaceAll("[^0-9]", "");
                if (!digits.isBlank()) {
                    max = Math.max(max, Integer.parseInt(digits));
                }
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }
}
