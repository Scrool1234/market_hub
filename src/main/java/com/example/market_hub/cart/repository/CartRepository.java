package com.example.market_hub.cart.repository;

import com.example.market_hub.cart.entity.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUserId(Long userId);

    @EntityGraph(attributePaths = {
            "cartItems",
            "cartItems.productVariant",
            "cartItems.productVariant.product"
    })
    Optional<Cart> findWithItemsById(Long id);
}
