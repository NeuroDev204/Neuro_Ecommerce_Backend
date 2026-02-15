package com.neuro.mapper;

import com.neuro.dto.request.product.CreateProductRequest;
import com.neuro.dto.request.product.ProductImageRequest;
import com.neuro.dto.request.product.UpdateProductRequest;
import com.neuro.dto.response.ProductResponse;
import com.neuro.entity.OrderDetails;
import com.neuro.entity.Product;
import com.neuro.entity.ProductImage;
import com.neuro.entity.Rating;
import com.neuro.enums.OrderStatus;
import com.neuro.repository.FlashSaleProductRepository;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "category.categoryId", source = "categoryId")
    @Mapping(target = "brand.brandId", source = "brandId")
    @Mapping(target = "productId", ignore = true)
    Product toProduct(CreateProductRequest request);

    @Mapping(target = "categoryName", source = "category.categoryName")
    @Mapping(target = "brandName", source = "brand.brandName")
    @Mapping(target = "parentId", source = "parentProduct.productId")
    @Mapping(target = "brandId", source = "brand.brandId")
    @Mapping(target = "categoryId", source = "category.categoryId")
    ProductResponse toProductResponse(Product product);

    // ✅ Bỏ qua productImages - xử lý thủ công
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "productId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "brand", ignore = true)
    @Mapping(target = "productImages", ignore = true)
    @Mapping(target = "parentProduct", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateProductFromRequest(UpdateProductRequest request, @MappingTarget Product product);

    default ProductImage toProductImage(ProductImageRequest req) {
        if (req == null) return null;
        return ProductImage.builder()
                .imageUrl(req.getImageUrl())
                .isThumbnail(Boolean.TRUE.equals(req.getIsThumbnail()))
                .build();
    }

    @AfterMapping
    default void linkImages(@MappingTarget Product product) {
        if (product.getProductImages() != null) {
            for (ProductImage img : product.getProductImages()) {
                img.setProduct(product);
            }
        }
    }
}
