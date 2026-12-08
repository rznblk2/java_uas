package com.budiluhur.tokogame.controller;

import com.budiluhur.tokogame.dto.AuthResponse;
import com.budiluhur.tokogame.dto.CustomerRequest;
import com.budiluhur.tokogame.dto.LoginRequest;
import com.budiluhur.tokogame.exception.BusinessValidationException;
import com.budiluhur.tokogame.model.Customer;
import com.budiluhur.tokogame.model.Employee;
import com.budiluhur.tokogame.repository.CustomerRepository;
import com.budiluhur.tokogame.repository.EmployeeRepository;
import com.budiluhur.tokogame.security.JwtUtils;
import com.budiluhur.tokogame.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final CatalogService catalogService;
    private final JwtUtils jwtUtils;

    public AuthController(
            EmployeeRepository employeeRepository,
            CustomerRepository customerRepository,
            CatalogService catalogService,
            JwtUtils jwtUtils) {
        this.employeeRepository = employeeRepository;
        this.customerRepository = customerRepository;
        this.catalogService = catalogService;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/login")
    public ResponseEntity<?> staffLogin(@Valid @RequestBody LoginRequest request) {
        Employee emp = employeeRepository.findActiveByIdentifier(request.getUsername().trim())
                .orElse(null);
        if (emp == null || !request.getPassword().equals(emp.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Username/ID staf atau kata sandi tidak sesuai."));
        }
        String token = jwtUtils.generateToken(emp.getUsername(), emp.getRole(), emp.getId());
        return ResponseEntity.ok(new AuthResponse(
                token, emp.getId(), emp.getUsername(), emp.getName(), emp.getRole(), emp.getPositionTitle()
        ));
    }

    @PostMapping("/customer/login")
    public ResponseEntity<?> customerLogin(@Valid @RequestBody LoginRequest request) {
        Customer c = customerRepository.findByEmailIgnoreCase(request.getUsername().trim()).orElse(null);
        if (c == null || c.getPassword() == null || !request.getPassword().equals(c.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Email atau kata sandi pembeli tidak sesuai."));
        }
        return ResponseEntity.ok(c);
    }

    @PostMapping("/customer/register")
    public ResponseEntity<Customer> customerRegister(@Valid @RequestBody CustomerRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BusinessValidationException("Email wajib diisi saat mendaftar.");
        }
        if (customerRepository.findByEmailIgnoreCase(request.getEmail().trim()).isPresent()) {
            throw new BusinessValidationException("Email tersebut sudah terdaftar. Silakan masuk dengan akun Anda.");
        }
        Customer saved = catalogService.saveCustomer(null, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
