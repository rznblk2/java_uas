package com.budiluhur.tokogame.repository;

import com.budiluhur.tokogame.model.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesOrderRepository extends JpaRepository<SalesOrder, String> {
    List<SalesOrder> findAllByOrderBySaleDateDescReceiptNumberDesc();
    List<SalesOrder> findByCustomerIdOrderBySaleDateDescReceiptNumberDesc(String customerId);
}
