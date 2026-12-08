package com.budiluhur.tokogame.repository;

import com.budiluhur.tokogame.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, String> {

    @Query("SELECT e FROM Employee e WHERE (LOWER(e.username) = LOWER(:identifier) OR LOWER(e.id) = LOWER(:identifier)) AND e.workStatus = 'Aktif'")
    Optional<Employee> findActiveByIdentifier(@Param("identifier") String identifier);
}
