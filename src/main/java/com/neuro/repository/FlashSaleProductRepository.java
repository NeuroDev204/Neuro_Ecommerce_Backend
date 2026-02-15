package com.neuro.repository;

import com.neuro.entity.FlashSaleProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FlashSaleProductRepository extends JpaRepository<FlashSaleProduct, Integer > {

    @Query("""
        SELECT fsp
        FROM FlashSaleProduct fsp
        WHERE fsp.product.productId = :productId
          AND fsp.flashSale.startDate <= :now
          AND fsp.flashSale.endDate >= :now
    """)
    Optional<FlashSaleProduct> findActiveFlashSaleByProduct(
            @Param("productId") String productId,
            @Param("now") LocalDateTime now
    );
    List<FlashSaleProduct> findByFlashSale_FlashSaleId(String flashSaleId);
}
