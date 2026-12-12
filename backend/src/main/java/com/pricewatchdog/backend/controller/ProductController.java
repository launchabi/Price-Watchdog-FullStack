package com.pricewatchdog.backend.controller;

import com.pricewatchdog.backend.dto.ProductRequest;
import com.pricewatchdog.backend.dto.ProductResponse;
import com.pricewatchdog.backend.security.CurrentUserService;
import com.pricewatchdog.backend.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public List<ProductResponse> getProducts(){
        return productService.list(currentUserService.getCurrentUserId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest req){
        return productService.create(currentUserService.getCurrentUserId(), req);
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest req){
        return productService.update(currentUserService.getCurrentUserId(), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id){
        productService.delete(currentUserService.getCurrentUserId(), id);
    }

}
