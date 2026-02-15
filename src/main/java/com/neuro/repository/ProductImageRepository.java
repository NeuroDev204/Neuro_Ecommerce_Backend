package com.neuro.repository;

import com.neuro.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Integer> {

    // 🔍 Lấy tất cả ảnh của một sản phẩm
    List<ProductImage> findByProduct_ProductId(String productId);

    // 🔍 Xóa toàn bộ ảnh theo productId (nếu cần cập nhật lại)
    void deleteByProduct_ProductId(String productId);

    // 🔍 Tìm ảnh thumbnail của 1 sản phẩm
    ProductImage findFirstByProduct_ProductIdAndIsThumbnailTrue(String productId);
}
