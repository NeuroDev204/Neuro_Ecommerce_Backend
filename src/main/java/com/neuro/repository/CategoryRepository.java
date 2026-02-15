
package com.neuro.repository;


import com.neuro.entity.Category;
import com.neuro.enums.CategoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    boolean existsByCategoryName(String categoryName);
    List<Category> findByCategoryStatus(CategoryStatus categoryStatus);
    Optional<Category> findByCategoryName(String categoryName);

}

