package com.example.product_service.product.dto;

import lombok.Data;

@Data
public class ProductUpdateRequest {
    private String name;
    private String description;
    private Double price;
    private Integer stock;
    private String category;
}

