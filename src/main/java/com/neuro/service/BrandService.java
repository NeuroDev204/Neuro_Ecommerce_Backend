package com.neuro.service;

import com.neuro.entity.Brand;
import com.neuro.exception.AppException;
import com.neuro.exception.BrandErrorCode;
import com.neuro.repository.BrandRepository;
import com.cloudinary.api.exceptions.ApiException;
import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
@Slf4j
public class BrandService {
    BrandRepository brandRepository;


    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public Brand createBrand(Brand brand){
        brandRepository.save(brand);
        return brand;
    }
    public Brand getBrand(String brandName){
        return brandRepository.findByBrandName(brandName);
    }


    public Brand getBrandById(Integer brandId){
        return brandRepository.findById(brandId)
                .orElseThrow(() -> new AppException(BrandErrorCode.BrandNotFound));
    }

    public List<Brand> getAllBrands(){
        return brandRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public Brand updateBrandById(Integer brandId,Brand brand){
        var existingBrand = brandRepository.findById(brandId);
        if(existingBrand.isEmpty()){
            throw new AppException(BrandErrorCode.BrandNotFound);
        }
        if (brand.getBrandName() != null) {
            existingBrand.get().setBrandName(brand.getBrandName());
        }
        if (brand.getOriginalName() != null) {
            existingBrand.get().setOriginalName(brand.getOriginalName());
        }
        return brandRepository.save(existingBrand.get());

    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public String deleteBrandById(Integer brandId){
        var existingBrand = brandRepository.findById(brandId);
        if(existingBrand.isEmpty()){
            throw new AppException(BrandErrorCode.BrandNotFound);
        }
        brandRepository.delete(existingBrand.get());
        return "Brand deleted successfully";
    }

}
