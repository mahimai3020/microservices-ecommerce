package com.example.product_service.product.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.product_service.common.ApiException;
import com.example.product_service.product.dto.*;
import com.example.product_service.product.entity.Product;
import com.example.product_service.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repo;

    // ================= CREATE =================
    @Transactional
    public Product create(ProductRequest request, LoggedInUser user) {

        validateUser(user);
        validateCreatePermission(user);

        if (request.getPrice() < 0)
            throw new ApiException("Price cannot be negative");

        if (request.getStock() < 0)
            throw new ApiException("Stock cannot be negative");

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory());

        product.setSeller(user.getId());
        product.setCreatedBy(user.getId());
        product.setCreatedByName(user.getUsername());

        return repo.save(product);
    }

    // ================= GET =================
    public List<Product> getAll() {
        return repo.findByDeletedFalse();
    }

    public Product getById(Long id) {
        return repo.findById(id)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new ApiException("Product not found"));
    }

    // ================= UPDATE =================
    @Transactional
    public Product update(Long id, ProductUpdateRequest req, LoggedInUser user) {

        validateUser(user);

        Product product = getById(id);
        validateUpdatePermission(user, product);

        if (req.getName() != null)
            product.setName(req.getName());
        if (req.getDescription() != null)
            product.setDescription(req.getDescription());
        if (req.getPrice() != null)
            product.setPrice(req.getPrice());
        if (req.getStock() != null)
            product.setStock(req.getStock());
        if (req.getCategory() != null)
            product.setCategory(req.getCategory());

        product.setUpdatedBy(user.getId());
        product.setUpdatedByName(user.getUsername());
        product.setUpdatedAt(LocalDateTime.now());

        return repo.save(product);
    }

    // ================= DELETE =================
    @Transactional
    public void delete(Long id, LoggedInUser user) {

        validateUser(user);

        if (!List.of("admin", "super_admin").contains(user.getRole()))
            throw new AccessDeniedException("You are not allowed");

        Product product = getById(id);

        product.setDeleted(true);
        product.setDeletedAt(LocalDateTime.now());
        product.setDeletedBy(user.getId());
        product.setDeletedByName(user.getUsername());

        repo.save(product);
    }

    // ================= COMMON =================
    private void validateUser(LoggedInUser user) {
        if (user == null)
            throw new AccessDeniedException("Please login again");
    }

    private void validateCreatePermission(LoggedInUser user) {
        String role = user.getRole().toLowerCase();
        if (!role.equals("seller") && !role.equals("admin") && !role.equals("super_admin"))
            throw new AccessDeniedException("You are not allowed");
    }

    private void validateUpdatePermission(LoggedInUser user, Product product) {

        String role = user.getRole();

        if ("admin".equals(role) || "super_admin".equals(role))
            return;

        if ("seller".equals(role) && product.getSeller().equals(user.getId()))
            return;

        throw new AccessDeniedException("You cannot update this product");
    }
}
