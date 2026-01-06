package com.lecture.querydsl.controller;

import com.lecture.querydsl.dto.ProductDto;
import com.lecture.querydsl.dto.ProductSearchCondition;
import com.lecture.querydsl.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    
    private final ProductRepository productRepository;
    
    @GetMapping("/search")
    public Page<ProductDto> searchProducts(ProductSearchCondition condition, Pageable pageable) {
        return productRepository.searchProducts(condition, pageable);
    }
}
