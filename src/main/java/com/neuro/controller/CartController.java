package com.neuro.controller;

import com.neuro.dto.response.ApiResponse;
import com.neuro.entity.Cart_Items;
import com.neuro.service.CartService;
import jakarta.servlet.http.HttpSession;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/carts")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class CartController {
    CartService cartService;

    @GetMapping
    public ApiResponse<Page<Cart_Items>> getCarts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size

    ) {
        return ApiResponse.<Page<Cart_Items>>builder()
                .result(cartService.getCartItems(page,size))
                .build();
    }
    @PostMapping("/add")
    public ApiResponse<Void> addToCart(@RequestParam String productId,
                                       @RequestParam(defaultValue = "1") int quantity
                                       ) {
        cartService.addToCart(productId, quantity);
        return ApiResponse.<Void>builder()
                .status(200)
                .message("Thêm sản phẩm vào giỏ thành công")
                .build();
    }
    @DeleteMapping("/remove/{productId}")
    public ApiResponse<Void> removeFromCart(@PathVariable String productId) {
        cartService.removeFromCart(productId);
        return ApiResponse.<Void>builder()
                .status(200)
                .message("Xóa sản phẩm khỏi giỏ thành công")
                .build();
    }
    @DeleteMapping("/remove-all")
    public ApiResponse<Void> removeAllFromCart() {
        cartService.clearCart();
        return ApiResponse.<Void>builder()
                .status(200)
                .message("Đã xóa toàn bộ giỏ hàng")
                .build();
    }
    @PutMapping("/update/{productId}")
    public ApiResponse<?> updateCartItem(
            @PathVariable String productId,
            @RequestParam int quantity
    ) {
        Cart_Items updatedItem = cartService.updateCartItem(productId, quantity);
        if (updatedItem == null) {
            return ApiResponse.builder()
                    .status(400)
                    .message("Sản phẩm không tồn tại trong giỏ hàng")
                    .build();
        }
        return ApiResponse.builder()
                .message("Sản phẩm đã được cập nhật")
                .build();
    }

}
