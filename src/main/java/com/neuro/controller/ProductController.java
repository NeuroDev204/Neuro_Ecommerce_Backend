package com.neuro.controller;

import com.neuro.dto.request.ProductReportRequest;
import com.neuro.dto.request.product.CreateProductRequest;
import com.neuro.dto.request.product.UpdateProductRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.ProductResponse;
import com.neuro.service.ProductService;
import com.cloudinary.Api;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;


@RestController
@Data
@RequestMapping("/products")
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductController {
    ProductService productService;


    @GetMapping("/day")
    public ResponseEntity<List<ProductReportRequest>> getTodayReport() {
        return ResponseEntity.ok(productService.getProductReportToday());
    }

    @GetMapping("/month")
    public ResponseEntity<List<ProductReportRequest>> getCurrentMonthReport() {
        return ResponseEntity.ok(productService.getProductReportCurrentMonth());
    }

    @GetMapping("/day/{date}")
    public ResponseEntity<List<ProductReportRequest>> getReportByDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(productService.getProductReportByDate(date));
    }

    @GetMapping("/month/{year}/{month}")
    public ResponseEntity<List<ProductReportRequest>> getReportByMonth(@PathVariable int year, @PathVariable int month) {
        return ResponseEntity.ok(productService.getProductReportByMonth(year, month));
    }
    @PostMapping
    public ApiResponse<ProductResponse> createProduct(@RequestBody CreateProductRequest createProductRequest){
        return ApiResponse.<ProductResponse>builder()
                .result(productService.createProduct(createProductRequest))
                .build();
    }
    @PutMapping("/{productId}")
    public ApiResponse<ProductResponse> updateProduct(@PathVariable String productId, @RequestBody UpdateProductRequest updateProductRequest){
        return ApiResponse.<ProductResponse>builder()
                .result(productService.updateProduct(productId, updateProductRequest))
                .build();
    }
    @DeleteMapping("/{productId}")
    public ApiResponse<String> deleteProduct(@PathVariable String productId){
        return ApiResponse.<String>builder()
                .result(productService.deleteProductById(productId))
                .build();
    }
    @GetMapping
    public ApiResponse<Page<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.<Page<ProductResponse>>builder()
                .result(productService.getAllProduct(page, size))
                .build();
    }

    @GetMapping("/brands/{brandId}")
    public ApiResponse<Page<ProductResponse>> getAllProductsByBrandId(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @PathVariable Integer brandId
    ){
        return ApiResponse.<Page<ProductResponse>>builder()
                .result(productService.getAllProductByBrandId(page, size, brandId))
                .build();
    }
    @GetMapping("/categories/{categoryId}")
    public ApiResponse<Page<ProductResponse>> getAllProductsByCategoryId(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @PathVariable Integer categoryId
    ){
        return ApiResponse.<Page<ProductResponse>>builder()
                .result(productService.getAllProductByCategoryId(page, size, categoryId))
                .build();
    }
    @GetMapping("/{productId}")
    public ApiResponse<ProductResponse> getProductById(@PathVariable String productId){
        return ApiResponse.<ProductResponse>builder()
                .result(productService.getProductById(productId))
                .build();
    }

    @GetMapping("/slug/{slug}")
    public ApiResponse<ProductResponse> getProductBySlug(@PathVariable String slug){
        return ApiResponse.<ProductResponse>builder()
                .result(productService.getProductBySlug(slug))
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<Page<ProductResponse>> searchProducts(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<ProductResponse> result = productService.getProductsByProductNameContainingIgnoreCase(page, size,  name);

        return ApiResponse.<Page<ProductResponse>>builder()
                .message("Search products successfully")
                .result(result)
                .build();
    }
    @PostMapping("/import")
    public ApiResponse<String> importProducts(@RequestParam("file") MultipartFile file) {
        productService.importFromExcel(file);
        return ApiResponse.<String>builder()
                .result("Import thành công!")
                .build();
    }


}
