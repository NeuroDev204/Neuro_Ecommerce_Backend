package com.neuro.repository;

import com.neuro.entity.Brand;
import com.neuro.entity.Category;
import com.neuro.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, String>  {
    Page<Product> findAllByBrandAndParentProductIsNull(Brand brand, Pageable pageable);
    Page<Product> findAllByCategoryAndParentProductIsNull(Category category, Pageable pageable);
    Page<Product> findAllByProductNameContainingIgnoreCaseAndParentProductIsNull(String productName, Pageable pageable);
    Boolean existsBySlug(String slug);

    @Query("""
        SELECT p.productId, p.productName, p.price, p.quantity, p.status,
               p.slug, p.createdAt, p.updatedAt, c.categoryName, b.brandName
        FROM Product p
        JOIN p.category c
        JOIN p.brand b
   """)
    List<Object[]> getProductReport();


    Optional<Product> findBySlug(String s);

    Page<Product> findByParentProductIsNull(Pageable pageable);

    // Ghi đè lại findById
    @Query(value = "SELECT * FROM products WHERE BINARY product_id = :id", nativeQuery = true)
    Optional<Product> findById(@Param("id") String id);

    @Modifying
    @Query("UPDATE Product p SET p.parentProduct = NULL WHERE p.parentProduct.productId = :parentId")
    void setParentProductToNull(@Param("parentId") String parentId);

}
