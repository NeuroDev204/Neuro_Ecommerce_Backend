package com.neuro.controller;

import com.neuro.dto.response.ApiResponse;
import com.neuro.entity.Brand;
import com.neuro.service.BrandService;
import com.cloudinary.Api;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("brands")
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class BrandController {
    BrandService  brandService;

    @PostMapping
    public ApiResponse<Brand> createBrand(@RequestBody Brand brand){
        return ApiResponse.<Brand>builder()
                .result(brandService.createBrand(brand))
                .build();
    }
    @GetMapping()
    public ApiResponse<List<Brand>> getAllBrands(){
        return ApiResponse.<List<Brand>>builder()
                .result(brandService.getAllBrands())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<Brand> getBrandById(@PathVariable Integer id) {
        return ApiResponse.<Brand>builder()
                .result(brandService.getBrandById(id))
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<Brand> getBrandByName(@RequestParam("name") String name) {
        return ApiResponse.<Brand>builder()
                .result(brandService.getBrand(name))
                .build();
    }
    @PutMapping("/{brandId}")
    public ApiResponse<Brand> updateBrand(@PathVariable Integer brandId,@RequestBody Brand brand){
        return ApiResponse.<Brand>builder()
                .result(brandService.updateBrandById(brandId,brand))
                .build();
    }
    @DeleteMapping("/{brandId}")
    public ApiResponse<String> deleteBrand(@PathVariable Integer brandId){
        return ApiResponse.<String>builder()
                .result(brandService.deleteBrandById(brandId))
                .build();
    }

}
