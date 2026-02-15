package com.neuro.service;

import com.neuro.dto.request.product.CreateProductRequest;
import com.neuro.dto.request.product.ProductImageRequest;
import com.neuro.dto.request.product.UpdateProductRequest;
import com.neuro.dto.request.ProductReportRequest;
import com.neuro.dto.response.ProductResponse;
import com.neuro.entity.*;
import com.neuro.enums.CategoryStatus;
import com.neuro.exception.AppException;
import com.neuro.exception.ProductErrorCode;
import com.neuro.mapper.ProductMapper;
import com.neuro.repository.*;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductService {
    CategoryRepository categoryRepository;
    ProductRepository productRepository;
    ProductMapper productMapper;
    BrandRepository brandRepository;
    OrderDetailsRepository orderDetailsRepository;
    ProductImageRepository productImageRepository;

    private final FlashSaleProductRepository flashSaleProductRepository;

    public List<ProductReportRequest> getProductReportByDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = start.plusDays(1).minusNanos(1);
        return orderDetailsRepository.getProductReport(start, end);
    }

    public List<ProductReportRequest> getProductReportByMonth(int year, int month) {
        LocalDate firstDay = LocalDate.of(year, month, 1);
        LocalDateTime start = firstDay.atStartOfDay();
        LocalDateTime end = firstDay.plusMonths(1).atStartOfDay().minusNanos(1);
        return orderDetailsRepository.getProductReport(start, end);
    }

    public List<ProductReportRequest> getProductReportToday() {
        return getProductReportByDate(LocalDate.now());
    }

    public List<ProductReportRequest> getProductReportCurrentMonth() {
        LocalDate today = LocalDate.now();
        return getProductReportByMonth(today.getYear(), today.getMonthValue());
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ProductResponse createProduct(CreateProductRequest createProductRequest) {

        Product parentProduct = null;
        if (createProductRequest.getParentId() != null && !createProductRequest.getParentId().trim().isEmpty()) {
            parentProduct = productRepository.findById(createProductRequest.getParentId())
                    .orElseThrow(() -> new AppException(ProductErrorCode.PARENT_PRODUCT_NOT_FOUND));

            if (parentProduct.getParentProduct() != null) {
                throw new AppException(ProductErrorCode.INVALID_PARENT_PRODUCT);
            }
        }

        // Map request to product
        Product product = productMapper.toProduct(createProductRequest);

        if (parentProduct != null) {
            product.setParentProduct(parentProduct);
        }

        // Link product images
        if (product.getProductImages() != null) {
            product.getProductImages().forEach(img -> img.setProduct(product));
        }

        // Set timestamps
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        // Save product
        Product savedProduct = productRepository.save(product);

        return handleViewProduct(savedProduct);
    }

    public Page<ProductResponse> getAllProduct(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return handleViewProducts(productRepository.findByParentProductIsNull(pageable));
    }

    public Page<ProductResponse> getAllProductByCategoryId(int page, int size, Integer categoryId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new AppException(ProductErrorCode.CATEGORY_NOT_FOUND));

        return handleViewProducts(productRepository.findAllByCategoryAndParentProductIsNull(category, pageable));
//        return productRepository.findAllByCategory(category, pageable)
//                .map(productMapper::toProductResponse);
    }

    public Page<ProductResponse> getAllProductByBrandId(int page, int size, Integer brandId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new AppException(ProductErrorCode.BRAND_NOT_FOUND));
        return handleViewProducts(productRepository.findAllByBrandAndParentProductIsNull(brand, pageable));
//        return productRepository.findAllByBrand(brand,pageable)
//                .map(productMapper::toProductResponse);
    }

    public Page<ProductResponse> getProductsByProductNameContainingIgnoreCase
            (int page, int size, String productName) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return handleViewProducts(productRepository.findAllByProductNameContainingIgnoreCaseAndParentProductIsNull(productName, pageable));
//        return productRepository.findAllByProductNameContainingIgnoreCase(productName,pageable)
//                .map(productMapper::toProductResponse);

    }

    public ProductResponse getProductById(String productId) {
        Product result = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));
        return handleViewProduct(result);
//        return productMapper.toProductResponse(result);
    }

    public ProductResponse getProductBySlug(String slug) {
        var result = productRepository.findBySlug(slug)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));
        return handleViewProduct(result);
//        return productMapper.toProductResponse(result);
    }


    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Transactional
    public ProductResponse updateProduct(String productId, UpdateProductRequest updateProductRequest) {
        System.out.println("Transaction active: " + TransactionSynchronizationManager.isActualTransactionActive());
        System.out.println("Request productId: [" + productId + "] length=" + productId.length());

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));

        System.out.println("Product found: " + product.getProductName());

        Brand brand = null;
        Category category = null;

        // Validate và set Brand
        if (updateProductRequest.getBrandId() != null) {
            brand = brandRepository.findById(updateProductRequest.getBrandId())
                    .orElseThrow(() -> new AppException(ProductErrorCode.BRAND_NOT_FOUND));
        }

        // Validate và set Category
        if (updateProductRequest.getCategoryId() != null) {
            category = categoryRepository.findById(updateProductRequest.getCategoryId())
                    .orElseThrow(() -> new AppException(ProductErrorCode.CATEGORY_NOT_FOUND));
        }

        //  XỬ LÝ PARENT PRODUCT
        if (updateProductRequest.getParentId() != null) {
            if (updateProductRequest.getParentId().trim().isEmpty()) {
                //  Nếu parentId = "" (empty string) → Xóa parent (set null)
                product.setParentProduct(null);
            } else {
                // Nếu parentId có giá trị → Set parent mới

                // 1. Kiểm tra không được set chính nó làm parent
                if (updateProductRequest.getParentId().equals(productId)) {
                    throw new AppException(ProductErrorCode.INVALID_PARENT_PRODUCT_SELF);
                }

                //  Tìm parent product
                Product parentProduct = productRepository.findById(updateProductRequest.getParentId())
                        .orElseThrow(() -> new AppException(ProductErrorCode.PARENT_PRODUCT_NOT_FOUND));

                //  Kiểm tra parent product không được có parent (chỉ cho phép 1 cấp)
                if (parentProduct.getParentProduct() != null) {
                    throw new AppException(ProductErrorCode.INVALID_PARENT_PRODUCT_LEVEL);
                }

                //  Kiểm tra product hiện tại không được là parent của parentProduct
                //    (tránh circular: A là parent của B, nhưng lại set B làm parent của A)
                if (product.getProductOptions() != null &&
                        product.getProductOptions().stream()
                                .anyMatch(child -> child.getProductId().equals(parentProduct.getProductId()))) {
                    throw new AppException(ProductErrorCode.CIRCULAR_PARENT_REFERENCE);
                }

                // Set parent mới
                product.setParentProduct(parentProduct);
            }
        }
        //  Nếu updateProductRequest.getParentId() == null → Không thay đổi parent (giữ nguyên)

        // Map các field khác (trừ productImages và parentProduct)
        productMapper.updateProductFromRequest(updateProductRequest, product);

        // Set brand và category
        if (brand != null) {
            product.setBrand(brand);
        }
        if (category != null) {
            product.setCategory(category);
        }

        product.setUpdatedAt(LocalDateTime.now());

        // ✅ Xử lý productImages riêng
        if (updateProductRequest.getProductImages() != null) {
            // Xóa ảnh cũ
            product.getProductImages().clear();

            // Thêm ảnh mới
            updateProductRequest.getProductImages().forEach(imageRequest -> {
                ProductImage productImage = ProductImage.builder()
                        .imageUrl(imageRequest.getImageUrl())
                        .isThumbnail(Boolean.TRUE.equals(imageRequest.getIsThumbnail()))
                        .product(product)
                        .build();
                product.getProductImages().add(productImage);
            });
        }

        // ✅ Link lại product cho các ảnh còn lại (nếu có)
        if (product.getProductImages() != null) {
            product.getProductImages().forEach(img -> img.setProduct(product));
        }

        return handleViewProduct(productRepository.save(product));
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Transactional
    public String deleteProductById(String productId) {
        var product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));

        // Set parent_id = NULL cho tất cả sản phẩm con
        productRepository.setParentProductToNull(productId);

        // Xóa sản phẩm cha
        productRepository.delete(product);
        return "Product has been deleted";
    }

    public Page<ProductResponse> handleViewProducts(Page<Product> productPage) {
        return productPage.map(this::handleViewProduct);
    }

    public ProductResponse handleViewProduct(Product product) {
        ProductResponse response = productMapper.toProductResponse(product);
        response.setRating(rating(product));
        response.setRatingCount(ratingCount(product));
        response.setSoldCount(soldCount(product));
        response.setSalePrice(salePrice(product));   // giá giảm (nếu có flash sale)
        response.setQuantityLeft(product.getQuantity() - response.getSoldCount());

        if (product.getProductOptions() != null && !product.getProductOptions().isEmpty()) {
            Set<ProductResponse> optionResponses = product.getProductOptions()
                    .stream()
                    .map(this::handleViewProduct) // đệ quy map sang response
                    .collect(Collectors.toSet());
            response.setProductOptions(optionResponses);
        }

        return response;
    }

    public double rating(Product product) {
        double sum = 0.0;
        int count = 0;
        if (product.getRatings() != null) {
            for (Rating rating : product.getRatings()) {
                sum += rating.getRating();
                count++;
            }
        }

        return (count == 0) ? 0.0 : sum / count;
    }

    public int ratingCount(Product product) {
        if (product.getRatings() != null) {

            return product.getRatings().size();
        }
        return 0;
    }

    public int soldCount(Product product) {
        int sum = 0;
        if (product.getOrderDetails() != null) {
            for (OrderDetails orderDetails : product.getOrderDetails()) {
                sum += orderDetails.getQuantity();
            }
        }

        return sum;
    }


    public Double salePrice(Product product) {
        return flashSaleProductRepository.findActiveFlashSaleByProduct(
                        product.getProductId(),
                        LocalDateTime.now()
                )
                .map(flashSaleProduct -> {
                    double discountPercent = flashSaleProduct.getDiscountPercent();

                    return product.getPrice() * (1 - discountPercent / 100.0);
                })
                .orElse(product.getPrice()); // Nếu không có flash sale thì giữ nguyên giá gốc
    }

    public List<Product> importFromExcel(MultipartFile file) {
        List<Product> products = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Bỏ qua dòng tiêu đề (header)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String productName = getString(row, 0);
                String description = getString(row, 1);
                Double price = getNumeric(row, 2);
                Integer quantity = getNumeric(row, 3).intValue();
                String status = getString(row, 4);
                String slug = getString(row, 5);
                String categoryName = getString(row, 6);
                String brandName = getString(row, 7);
                String expirationDate = getString(row, 8);
                String imageUrl = getString(row, 9);

                // --- Kiểm tra Category ---
                Category category = categoryRepository.findByCategoryName(categoryName)
                        .orElseThrow(() -> new RuntimeException("❌ Category không tồn tại: " + categoryName));
                // --- check brand ----
                Brand brand = brandRepository.findByBrandName(brandName);
                if (brand == null) {
                    throw new RuntimeException("❌ Brand không tồn tại: " + brandName);
                }

                // --- Tạo Product ---
                Product product = Product.builder()
                        .productName(productName)
                        .description(description)
                        .price(price)
                        .quantity(quantity)
                        .status(status)
                        .slug(slug)
                        .expirationDate(expirationDate)
                        .category(category)
                        .brand(brand)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();

                Product saved = productRepository.save(product);

                // --- Thêm ProductImage ---
                if (imageUrl != null && !imageUrl.isBlank()) {
                    ProductImage image = ProductImage.builder()
                            .product(saved)
                            .imageUrl(imageUrl)
                            .isThumbnail(true)
                            .build();
                    productImageRepository.save(image);
                }

                products.add(saved);
            }

        } catch (Exception e) {
            throw new RuntimeException("❌ Lỗi khi import file Excel: " + e.getMessage(), e);
        }

        return products;
    }

    private String getString(Row row, int index) {
        Cell cell = row.getCell(index);
        return cell == null ? null : cell.getStringCellValue().trim();
    }

    private Double getNumeric(Row row, int index) {
        Cell cell = row.getCell(index);
        if (cell == null) return 0.0;
        if (cell.getCellType() == CellType.NUMERIC) return cell.getNumericCellValue();
        if (cell.getCellType() == CellType.STRING) return Double.parseDouble(cell.getStringCellValue());
        return 0.0;
    }

    private String toSlug(String input) {
        if (input == null) return "";
        return input.trim().toLowerCase().replaceAll("[^a-z0-9]+", "-");
    }


}
