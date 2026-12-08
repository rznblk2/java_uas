package com.budiluhur.tokogame.service;

import com.budiluhur.tokogame.dto.EmployeeRequest;
import com.budiluhur.tokogame.dto.OperationalExpenseRequest;
import com.budiluhur.tokogame.dto.PayrollRequest;
import com.budiluhur.tokogame.exception.BusinessValidationException;
import com.budiluhur.tokogame.exception.ResourceNotFoundException;
import com.budiluhur.tokogame.model.Employee;
import com.budiluhur.tokogame.model.OperationalExpense;
import com.budiluhur.tokogame.model.PayrollRecord;
import com.budiluhur.tokogame.repository.EmployeeRepository;
import com.budiluhur.tokogame.repository.OperationalExpenseRepository;
import com.budiluhur.tokogame.repository.PayrollRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class StaffOperationsService {

    private final EmployeeRepository employeeRepository;
    private final PayrollRepository payrollRepository;
    private final OperationalExpenseRepository expenseRepository;
    private final CatalogService catalogService;
    private final SalesService salesService;

    public StaffOperationsService(
            EmployeeRepository employeeRepository,
            PayrollRepository payrollRepository,
            OperationalExpenseRepository expenseRepository,
            CatalogService catalogService,
            SalesService salesService) {
        this.employeeRepository = employeeRepository;
        this.payrollRepository = payrollRepository;
        this.expenseRepository = expenseRepository;
        this.catalogService = catalogService;
        this.salesService = salesService;
    }

    public List<Employee> getEmployees(String keyword) {
        List<Employee> all = employeeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        if (keyword == null || keyword.isBlank()) {
            return all;
        }
        String kw = keyword.trim().toLowerCase(Locale.ROOT);
        return all.stream()
                .filter(e -> e.getId().toLowerCase(Locale.ROOT).contains(kw)
                        || e.getUsername().toLowerCase(Locale.ROOT).contains(kw)
                        || e.getName().toLowerCase(Locale.ROOT).contains(kw)
                        || e.getRole().toLowerCase(Locale.ROOT).contains(kw)
                        || e.getPositionTitle().toLowerCase(Locale.ROOT).contains(kw))
                .toList();
    }

    public Employee saveEmployee(String editId, EmployeeRequest request) {
        Employee emp;
        if (editId == null || editId.isBlank()) {
            emp = new Employee();
            emp.setId(catalogService.generateNextId(employeeRepository.findAll().stream().map(Employee::getId).toList(), "KRY-"));
            emp.setPassword((request.getPassword() == null || request.getPassword().isBlank()) ? "staf123" : request.getPassword());
        } else {
            emp = employeeRepository.findById(editId)
                    .orElseThrow(() -> new ResourceNotFoundException("Karyawan '" + editId + "' tidak ditemukan."));
            if (request.getPassword() != null && !request.getPassword().isBlank()) {
                emp.setPassword(request.getPassword());
            }
        }
        emp.setUsername(request.getUsername().trim());
        emp.setName(request.getName().trim());
        emp.setRole(request.getRole().trim());
        emp.setPositionTitle(request.getPositionTitle().trim());
        emp.setPhone(request.getPhone());
        emp.setBaseSalary(request.getBaseSalary());
        emp.setWorkStatus((request.getWorkStatus() == null || request.getWorkStatus().isBlank()) ? "Aktif" : request.getWorkStatus());
        return employeeRepository.save(emp);
    }

    public void deleteEmployee(String id) {
        if ("KRY-001".equalsIgnoreCase(id)) {
            throw new BusinessValidationException("Akun Admin Utama tidak dapat dihapus.");
        }
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Karyawan '" + id + "' tidak ditemukan."));
        employeeRepository.delete(emp);
    }

    public List<PayrollRecord> getPayrolls() {
        return payrollRepository.findAllByOrderByPaymentDateDescIdDesc();
    }

    public PayrollRecord createPayroll(PayrollRequest request) {
        employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Karyawan '" + request.getEmployeeId() + "' tidak ditemukan."));

        int allowance = request.getAllowance() == null ? 0 : request.getAllowance();
        int deduction = request.getDeduction() == null ? 0 : request.getDeduction();
        int totalSalary = Math.max(0, request.getBaseSalary() + allowance - deduction);

        PayrollRecord pr = new PayrollRecord();
        pr.setId(salesService.nextMonthlyCode(payrollRepository.findAll().stream().map(PayrollRecord::getId).toList(), "GAJ-"));
        pr.setPaymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : LocalDate.now());
        pr.setSalaryPeriod(request.getSalaryPeriod().trim());
        pr.setEmployeeId(request.getEmployeeId().trim());
        pr.setBaseSalary(request.getBaseSalary());
        pr.setAllowance(allowance);
        pr.setDeduction(deduction);
        pr.setTotalSalary(totalSalary);
        pr.setPaymentMethod(request.getPaymentMethod().trim());
        pr.setPaymentStatus((request.getPaymentStatus() == null || request.getPaymentStatus().isBlank()) ? "Lunas" : request.getPaymentStatus());
        pr.setNotes(request.getNotes());
        return payrollRepository.save(pr);
    }

    public void deletePayroll(String id) {
        PayrollRecord pr = payrollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Data gaji '" + id + "' tidak ditemukan."));
        payrollRepository.delete(pr);
    }

    public List<OperationalExpense> getExpenses() {
        return expenseRepository.findAllByOrderByExpenseDateDescIdDesc();
    }

    public OperationalExpense createExpense(OperationalExpenseRequest request, String employeeId) {
        OperationalExpense exp = new OperationalExpense();
        exp.setId(salesService.nextMonthlyCode(expenseRepository.findAll().stream().map(OperationalExpense::getId).toList(), "OPS-"));
        exp.setExpenseDate(request.getExpenseDate() != null ? request.getExpenseDate() : LocalDate.now());
        exp.setCategory(request.getCategory().trim());
        exp.setDescription(request.getDescription().trim());
        exp.setAmount(request.getAmount());
        exp.setPaymentMethod(request.getPaymentMethod().trim());
        exp.setEmployeeId(employeeId);
        exp.setNotes(request.getNotes());
        return expenseRepository.save(exp);
    }

    public void deleteExpense(String id) {
        OperationalExpense exp = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Biaya operasional '" + id + "' tidak ditemukan."));
        expenseRepository.delete(exp);
    }
}
