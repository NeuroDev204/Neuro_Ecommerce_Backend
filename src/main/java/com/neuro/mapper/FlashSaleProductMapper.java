package com.neuro.mapper;


import com.neuro.dto.request.sale.FlashSaleProductRequest;
import com.neuro.dto.response.sale.FlashSaleProductResponse;
import com.neuro.entity.FlashSaleProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FlashSaleProductMapper {

    @Mapping(source = "flashSale.flashSaleId", target = "flashSaleId")
    @Mapping(source = "product.productId", target = "productId")
    FlashSaleProductResponse toResponse(FlashSaleProduct entity);

    // Request -> Entity (product & flashSale sẽ set ở Service)
    FlashSaleProduct toEntity(FlashSaleProductRequest request);
}
