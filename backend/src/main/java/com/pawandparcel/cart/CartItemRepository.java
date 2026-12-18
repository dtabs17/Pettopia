package com.pawandparcel.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pawandparcel.product.Product;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
    List<CartItem> findByProduct(Product product);
}
