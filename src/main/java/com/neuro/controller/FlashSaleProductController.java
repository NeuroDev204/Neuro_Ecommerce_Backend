package com.neuro.controller;


import com.neuro.dto.request.sale.FlashSaleProductRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.sale.FlashSaleProductResponse;
import com.neuro.service.FlashSaleProductService;
import com.neuro.service.FlashSaleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/flash-sale-products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FlashSaleProductController {

    FlashSaleProductService flashSaleProductService;
    FlashSaleService flashSaleService;

    @PostMapping
    public ApiResponse<FlashSaleProductResponse> create(@RequestBody FlashSaleProductRequest request) {
        return ApiResponse.<FlashSaleProductResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Flash sale product created successfully")
                .result(flashSaleProductService.createFlashSaleProduct(request))
                .build();
    }

    @GetMapping
    public ApiResponse<List<FlashSaleProductResponse>> getAll() {
        return ApiResponse.<List<FlashSaleProductResponse>>builder()
                .status(HttpStatus.OK.value())
                .result(flashSaleProductService.getAllFlashSaleProducts())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<FlashSaleProductResponse> getById(@PathVariable Integer id) {
        return ApiResponse.<FlashSaleProductResponse>builder()
                .status(HttpStatus.OK.value())
                .result(flashSaleProductService.getFlashSaleProductById(id))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<FlashSaleProductResponse> update(
            @PathVariable Integer id,
            @RequestBody FlashSaleProductRequest request
    ) {
        return ApiResponse.<FlashSaleProductResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Flash sale product updated successfully")
                .result(flashSaleProductService.updateFlashSaleProduct(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        flashSaleProductService.deleteFlashSaleProduct(id);
        return ApiResponse.<Void>builder()
                .status(HttpStatus.NO_CONTENT.value())
                .message("Flash sale product deleted successfully")
                .build();
    }

}

