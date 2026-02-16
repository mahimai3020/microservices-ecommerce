package com.example.product_service.product.dto;

import lombok.Data;

@Data
public class ProductReviewRequest {

    private Integer rating;
    private String comment;
}
