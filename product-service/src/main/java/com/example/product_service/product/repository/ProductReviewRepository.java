package com.example.product_service.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.product_service.product.entity.ProductReview;

public interface ProductReviewRepository
        extends JpaRepository<ProductReview, Long> {
}
