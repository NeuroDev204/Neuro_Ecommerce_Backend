package com.neuro.service;

import com.neuro.dto.request.sale.FlashSaleProductRequest;
import com.neuro.dto.response.sale.FlashSaleProductResponse;
import com.neuro.entity.FlashSale;
import com.neuro.entity.FlashSaleProduct;
import com.neuro.entity.Product;
import com.neuro.exception.AppException;
import com.neuro.exception.UserErrorCode;
import com.neuro.mapper.FlashSaleProductMapper;
import com.neuro.repository.FlashSaleProductRepository;
import com.neuro.repository.FlashSaleRepository;
import com.neuro.repository.ProductRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FlashSaleProductService {

    FlashSaleProductRepository flashSaleProductRepository;
    FlashSaleRepository flashSaleRepository;
    ProductRepository productRepository;
    FlashSaleProductMapper flashSaleProductMapper;

    public FlashSaleProductResponse createFlashSaleProduct(FlashSaleProductRequest request) {
        FlashSale flashSale = flashSaleRepository.findById(request.getFlashSaleId())
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        FlashSaleProduct entity = flashSaleProductMapper.toEntity(request);
        entity.setFlashSale(flashSale);
        entity.setProduct(product);

        return flashSaleProductMapper.toResponse(flashSaleProductRepository.save(entity));
    }

    public List<FlashSaleProductResponse> getAllFlashSaleProducts() {
        return flashSaleProductRepository.findAll()
                .stream()
                .map(flashSaleProductMapper::toResponse)
                .toList();
    }

    public FlashSaleProductResponse getFlashSaleProductById(Integer id) {
        FlashSaleProduct entity = flashSaleProductRepository.findById(id)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        return flashSaleProductMapper.toResponse(entity);
    }

    public FlashSaleProductResponse updateFlashSaleProduct(Integer id, FlashSaleProductRequest request) {
        FlashSaleProduct entity = flashSaleProductRepository.findById(id)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        FlashSale flashSale = flashSaleRepository.findById(request.getFlashSaleId())
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        entity.setQuantityLimit(request.getQuantityLimit());
        entity.setSoldCount(request.getSoldCount());
        entity.setDiscountPercent(request.getDiscountPercent());
        entity.setFlashSale(flashSale);
        entity.setProduct(product);

        return flashSaleProductMapper.toResponse(flashSaleProductRepository.save(entity));
    }

    public void deleteFlashSaleProduct(Integer id) {
        if (!flashSaleProductRepository.existsById(id)) {
            throw new AppException(UserErrorCode.USER_NOT_EXISTED);
        }
        flashSaleProductRepository.deleteById(id);
    }
}
