package com.budiluhur.tokogame.repository;

import com.budiluhur.tokogame.model.OperationalExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationalExpenseRepository extends JpaRepository<OperationalExpense, String> {
    List<OperationalExpense> findAllByOrderByExpenseDateDescIdDesc();
}
