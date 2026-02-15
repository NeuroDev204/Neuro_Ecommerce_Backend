package com.neuro.service;

import com.neuro.entity.Cart_Items;
import com.neuro.entity.Product;
import com.neuro.entity.User;
import com.neuro.entity.Wishlist;
import com.neuro.exception.AppException;
import com.neuro.exception.ProductErrorCode;
import com.neuro.exception.UserErrorCode;
import com.neuro.exception.WishlistErrorCode;
import com.neuro.repository.CartItemRepository;
import com.neuro.repository.ProductRepository;
import com.neuro.repository.UserRepository;
import com.neuro.repository.WishlistRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WishlistService {
    WishlistRepository wishlistRepository;
    UserRepository userRepository;
    ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;


    public List<Wishlist> findAllByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        var userId = authentication.getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        return wishlistRepository.findByUser(user);
    }

    public Wishlist addToWishlist( String productId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        var userId = authentication.getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));

        if(wishlistRepository.existsByUserAndProduct(user, product)){
            throw new AppException(WishlistErrorCode.PRODUCT_EXISTED_IN_WISHLIST);
        }
        Wishlist wishlist = Wishlist.builder()
                .user(user)
                .product(product)
                .build();
        return wishlistRepository.save(wishlist);

    }

    @Transactional
    public String removeFromWishlist( String productId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        var userId = authentication.getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));
        if(!wishlistRepository.existsByUserAndProduct(user, product)){
            throw new AppException(WishlistErrorCode.PRODUCT_NOT_EXISTED_IN_WISHLIST);
        }
        wishlistRepository.deleteByUserAndProduct(user, product);
        return "Sản phẩm đã bị xóa khỏi danh sách yêu thích!";
    }

    @Transactional
    public String deleteAllWishlistByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        var userId = authentication.getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        wishlistRepository.deleteAllByUser(user);
        return "Đã xóa tất cả sản phẩm khỏi danh sách yêu thích";
    }
    @Transactional(readOnly = true)
    public Integer countByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        var userId = authentication.getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        return wishlistRepository.countByUser(user);
    }
    @Transactional
    public String moveToCart(String productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        var userId = authentication.getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        Wishlist wishlist = wishlistRepository.findByUserAndProduct(user, product)
                .orElseThrow(() -> new AppException(WishlistErrorCode.PRODUCT_NOT_EXISTED_IN_WISHLIST));
        if(wishlist.isMoveToCart()){
            throw new AppException(WishlistErrorCode.PRODUCT_EXISTED_IN_CART);
        }
        Cart_Items cartItem = cartItemRepository.findByUserAndProduct(user, product)
                .orElseGet(() -> Cart_Items.builder()
                        .user(user)
                        .product(product)
                        .quantity(0)
                        .price(product.getPrice())
                        .build());

        cartItem.setQuantity(cartItem.getQuantity() + quantity);
        cartItemRepository.save(cartItem);

        wishlist.setMoveToCart(true);
        wishlistRepository.save(wishlist);


        return "Sản phẩm đã được thêm vào giỏ hàng";
    }
}
