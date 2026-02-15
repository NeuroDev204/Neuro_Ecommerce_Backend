package com.neuro.mapper;

import com.neuro.dto.response.sale.FlashSaleProductResponse;
import com.neuro.dto.response.sale.FlashSaleResponse;
import com.neuro.entity.FlashSale;
import com.neuro.entity.FlashSaleProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;


@Mapper(componentModel = "spring")
public interface FlashSaleMapper {

    @Mapping(source = "flashSaleId", target = "flashSaleId")
    @Mapping(source = "flashSaleName", target = "flashSaleName")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "flashSaleProducts", target = "products")
    FlashSaleResponse toResponse(FlashSale flashSale);

    @Mapping(source = "product.productName", target = "productName")
    FlashSaleProductResponse toProductResponse(FlashSaleProduct flashSaleProduct);

    List<FlashSaleProductResponse> toProductResponses(List<FlashSaleProduct> flashSaleProducts);
}
