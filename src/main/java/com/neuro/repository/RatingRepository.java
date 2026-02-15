package com.neuro.repository;

import com.neuro.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Integer> {
    List<Rating> findByProduct_ProductId(String productId);
    List<Rating> findByUser_UserId(String userId);
}
