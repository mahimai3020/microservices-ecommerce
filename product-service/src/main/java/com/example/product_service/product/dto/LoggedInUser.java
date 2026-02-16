package com.example.product_service.product.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoggedInUser {
    private Long id;
    private String username;
    private String role;
}
