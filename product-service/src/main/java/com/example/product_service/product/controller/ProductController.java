package com.example.product_service.product.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.product_service.common.ApiResponse;
import com.example.product_service.product.dto.*;
import com.example.product_service.product.entity.Product;
import com.example.product_service.product.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    // ================= CREATE =================
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Product>> create(
            @RequestBody ProductRequest request,
            @RequestAttribute("user") LoggedInUser user) {

        Product product = service.create(request, user);

        return ResponseEntity.ok(
                new ApiResponse<>(200, "Product created", product));
    }

    // ================= GET ALL =================
    @GetMapping
    public ApiResponse<List<Product>> getAll() {
        return new ApiResponse<>(200, "Products fetched", service.getAll());
    }

    // ================= GET BY ID =================
    @GetMapping("/{id}")
    public ApiResponse<Product> getById(@PathVariable Long id) {
        return new ApiResponse<>(200, "Product fetched", service.getById(id));
    }

    // ================= UPDATE =================
    @PutMapping("/update/{id}")
    public ApiResponse<Product> update(@PathVariable Long id,
            @RequestBody ProductUpdateRequest request,
            @RequestAttribute("user") LoggedInUser user) {

        Product product = service.update(id, request, user);

        return new ApiResponse<>(200, "Product updated successfully", product);
    }

    // ================= DELETE =================
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id,
            @RequestAttribute("user") LoggedInUser user) {

        service.delete(id, user);

        return new ApiResponse<>(200, "Product deleted successfully", null);
    }
}
