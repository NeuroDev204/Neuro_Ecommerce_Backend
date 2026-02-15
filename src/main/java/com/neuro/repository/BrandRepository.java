package com.neuro.repository;

import com.neuro.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand,Integer> {
    Brand findByBrandName(String brandName);
}
