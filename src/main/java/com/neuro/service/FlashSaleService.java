package com.neuro.service;

import com.neuro.dto.request.sale.FlashSaleRequest;
import com.neuro.dto.response.sale.FlashSaleProductResponse;
import com.neuro.dto.response.sale.FlashSaleResponse;
import com.neuro.entity.FlashSale;
import com.neuro.entity.FlashSaleProduct;
import com.neuro.entity.Product;
import com.neuro.entity.User;
import com.neuro.mapper.FlashSaleMapper;
import com.neuro.mapper.FlashSaleProductMapper;
import com.neuro.repository.FlashSaleProductRepository;
import com.neuro.repository.FlashSaleRepository;
import com.neuro.repository.ProductRepository;
import com.neuro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlashSaleService {

    private final FlashSaleRepository flashSaleRepository;
    private final FlashSaleProductRepository flashSaleProductRepository;
    private final FlashSaleMapper flashSaleMapper;
    private final FlashSaleProductMapper flashSaleProductMapper;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public FlashSaleResponse createFlashSale(FlashSaleRequest request, String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        FlashSale flashSale = FlashSale.builder()
                .flashSaleName(request.getFlashSaleName())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .user(user)
                .build();

        // add product vào sale
        Set<FlashSaleProduct> saleProducts = request.getProducts().stream().map(p -> {
            Product product = productRepository.findById(p.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            return FlashSaleProduct.builder()
                    .flashSale(flashSale)
                    .product(product)
                    .discountPercent(p.getDiscountPercent())
                    .quantityLimit(p.getQuantityLimit())
                    .soldCount(0)
                    .build();
        }).collect(Collectors.toSet());

        flashSale.setFlashSaleProducts(saleProducts);
        FlashSale saved = flashSaleRepository.save(flashSale);

        return flashSaleMapper.toResponse(saved);
    }

    public FlashSaleResponse updateFlashSale(String id, FlashSaleRequest request) {
        FlashSale sale = flashSaleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flash sale not found"));

        sale.setFlashSaleName(request.getFlashSaleName());
        sale.setStartDate(request.getStartDate());
        sale.setEndDate(request.getEndDate());

        flashSaleProductRepository.deleteAll(sale.getFlashSaleProducts());

        Set<FlashSaleProduct> newProducts = request.getProducts().stream().map(p -> {
            Product product = productRepository.findById(p.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            return FlashSaleProduct.builder()
                    .flashSale(sale)
                    .product(product)
                    .discountPercent(p.getDiscountPercent())
                    .quantityLimit(p.getQuantityLimit())
                    .soldCount(0)
                    .build();
        }).collect(Collectors.toSet());

        sale.setFlashSaleProducts(newProducts);

        FlashSale saved = flashSaleRepository.save(sale);
        return flashSaleMapper.toResponse(saved);
    }

    public void deleteFlashSale(String id) {
        flashSaleRepository.deleteById(id);
    }

    public FlashSaleResponse getFlashSaleById(String id) {
        return flashSaleMapper.toResponse(
                flashSaleRepository.findById(id).orElseThrow(() -> new RuntimeException("Flash sale not found"))
        );
    }

    public List<FlashSaleResponse> getAllFlashSales() {
        return flashSaleRepository.findAll()
                .stream().map(flashSaleMapper::toResponse).toList();
    }

    public List<FlashSaleProductResponse> getProductsByFlashSaleId(String flashSaleId) {
        return flashSaleProductRepository.findByFlashSale_FlashSaleId(flashSaleId)
                .stream()
                .map(flashSaleProductMapper::toResponse)
                .toList();
    }
}

