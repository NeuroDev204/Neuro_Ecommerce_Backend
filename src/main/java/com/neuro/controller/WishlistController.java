package com.neuro.controller;

import com.neuro.dto.response.ApiResponse;
import com.neuro.entity.Wishlist;
import com.neuro.service.WishlistService;
import com.cloudinary.Api;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wishlists")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WishlistController {
    WishlistService  wishlistService;

    @PostMapping("/{productId}")
    public ApiResponse<Wishlist> addWishlist(@PathVariable String productId) {
        return ApiResponse.<Wishlist>builder()
                .result(wishlistService.addToWishlist(productId))
                .build();
    }
    @GetMapping("")
    public ApiResponse<List<Wishlist>> getWishlists() {
        return ApiResponse.<List<Wishlist>>builder()
                .result(wishlistService.findAllByUser())
                .build();
    }
    @DeleteMapping("/{productId}")
    public ApiResponse<String> deleteWishlist( @PathVariable String productId) {
        return  ApiResponse.<String>builder()
                .result(wishlistService.removeFromWishlist(productId))
                .build();
    }
    @DeleteMapping("/all")
    public ApiResponse<String> deleteAllWishlists() {
        return ApiResponse.<String>builder()
                .result(wishlistService.deleteAllWishlistByUser())
                .build();
    }

    @PostMapping("/move-to-cart/{productId}")
    public ApiResponse<String> moveToCart(@PathVariable String productId,
                                        @RequestParam(defaultValue = "1") int quantity) {
        wishlistService.moveToCart(productId, quantity);
        return ApiResponse.<String>builder()
                .result(wishlistService.moveToCart(productId, quantity))
                .build();
    }
    @GetMapping("/count")
    public ApiResponse<Integer> countWishlistItems() {
        return ApiResponse.<Integer>builder()
                .result(wishlistService.countByUser())
                .build();
    }
}
