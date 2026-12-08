package com.budiluhur.tokogame.repository;

import com.budiluhur.tokogame.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByEmailIgnoreCase(String email);
    List<Customer> findByIdNotOrderByIdAsc(String excludedId);
}
