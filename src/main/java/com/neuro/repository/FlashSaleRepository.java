package com.neuro.repository;

import com.neuro.entity.FlashSale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface FlashSaleRepository extends JpaRepository<FlashSale, String> {

    @Query("""
        SELECT f.flashSaleName, SUM(p.soldCount * (p.product.price - (p.product.price * p.discountPercent / 100))) AS totalRevenue,
               SUM(p.soldCount) AS totalSold
        FROM FlashSale f JOIN f.flashSaleProducts p
        GROUP BY f.flashSaleName
    """)
    List<Object[]> getFlashSaleStatistics();
}
