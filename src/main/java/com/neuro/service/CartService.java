package com.neuro.service;

import com.neuro.entity.Cart_Items;
import com.neuro.entity.Product;
import com.neuro.entity.User;
import com.neuro.exception.AppException;
import com.neuro.exception.CartItemErrorCode;
import com.neuro.exception.ProductErrorCode;
import com.neuro.exception.UserErrorCode;
import com.neuro.repository.CartItemRepository;
import com.neuro.repository.ProductRepository;
import com.neuro.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CartService {
    ProductRepository productRepository;
    CartItemRepository cartItemRepository;
    UserRepository userRepository;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new AppException(UserErrorCode.USER_NOT_EXISTED);
        }
        return userRepository.findById(authentication.getName())
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
    }

    public void addToCart(String productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));
        User user = getCurrentUser();
        if(product.getQuantity() <=0 || quantity > product.getQuantity()) {
            throw  new AppException(ProductErrorCode.INSUFFICIENT_STOCK);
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
    }

    public Page<Cart_Items> getCartItems(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("quantity").ascending());
        User user = getCurrentUser();
        return cartItemRepository.findByUser(user, pageable);
    }

    @Transactional
    public void removeFromCart(String productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));

        User user = getCurrentUser();
        cartItemRepository.deleteByUserAndProduct(user, product);
    }
    @Transactional
    public void clearCart() {
        User user = getCurrentUser();
        List<Cart_Items> items = cartItemRepository.findByUser(user);
        cartItemRepository.deleteAll(items);
    }

    public Cart_Items updateCartItem(String productId, int quantity) {
        String userName = SecurityContextHolder.getContext().getAuthentication().getName();
        if (userName == null) {
            throw new AppException(UserErrorCode.USER_NOT_EXISTED);
        }
        User user = userRepository.findById(userName)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));

        Cart_Items cartItem = cartItemRepository.findByUserAndProduct(user, product)
                .orElseThrow(() -> new AppException(CartItemErrorCode.CART_ITEM_NOT_FOUND));

        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
            return null;
        }

        cartItem.setQuantity(quantity);
        return cartItemRepository.save(cartItem);
    }

}
