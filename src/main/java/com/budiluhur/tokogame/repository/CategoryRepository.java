package com.budiluhur.tokogame.repository;

import com.budiluhur.tokogame.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, String> {
    List<Category> findAllByOrderByIdAsc();
    boolean existsByNameIgnoreCase(String name);
}
