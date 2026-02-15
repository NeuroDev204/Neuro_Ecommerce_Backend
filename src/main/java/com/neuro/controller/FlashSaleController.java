package com.neuro.controller;

import com.neuro.dto.request.sale.FlashSaleRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.sale.FlashSaleProductResponse;
import com.neuro.dto.response.sale.FlashSaleResponse;
import com.neuro.service.FlashSaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/flash-sales")
@RequiredArgsConstructor
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    @PostMapping
    public ResponseEntity<FlashSaleResponse> create(
            @RequestBody FlashSaleRequest request,
            @RequestParam String userId) {
        return ResponseEntity.ok(flashSaleService.createFlashSale(request, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FlashSaleResponse> update(
            @PathVariable String id,
            @RequestBody FlashSaleRequest request) {
        return ResponseEntity.ok(flashSaleService.updateFlashSale(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        flashSaleService.deleteFlashSale(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlashSaleResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(flashSaleService.getFlashSaleById(id));
    }

    @GetMapping
    public ResponseEntity<List<FlashSaleResponse>> getAll() {
        return ResponseEntity.ok(flashSaleService.getAllFlashSales());
    }

    @GetMapping("/{id}/products")
    public ApiResponse<List<FlashSaleProductResponse>> getProducts(@PathVariable String id) {
        return ApiResponse.<List<FlashSaleProductResponse>>builder()
                .status(HttpStatus.OK.value())
                .result(flashSaleService.getProductsByFlashSaleId(id))
                .build();
    }
}

