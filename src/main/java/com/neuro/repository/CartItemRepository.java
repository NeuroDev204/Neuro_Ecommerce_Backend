package com.neuro.repository;

import com.neuro.entity.Cart_Items;
import com.neuro.entity.Product;
import com.neuro.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<Cart_Items, String> {
    Page<Cart_Items> findByUser(User user, Pageable pageable);
    List<Cart_Items> findByUser(User user);
    Optional<Cart_Items> findByUserAndProduct(User user, Product product);
    void deleteByUserAndProduct(User user, Product product);

    Optional<Cart_Items> findByUserUserIdAndProductProductId(String userId, String productId);
}
