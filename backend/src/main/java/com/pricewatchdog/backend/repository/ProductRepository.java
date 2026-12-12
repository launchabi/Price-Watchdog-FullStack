package com.pricewatchdog.backend.repository;

import com.pricewatchdog.backend.model.Product;
import com.pricewatchdog.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByUserId(Long userId);

    Optional<Product> findByIdAndUserId(Long id, Long userId);

    Long user(User user);
}
