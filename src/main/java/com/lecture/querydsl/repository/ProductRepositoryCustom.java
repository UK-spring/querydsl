package com.lecture.querydsl.repository;

import com.lecture.querydsl.dto.ProductDto;
import com.lecture.querydsl.dto.ProductSearchCondition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepositoryCustom {
    Page<ProductDto> searchProducts(ProductSearchCondition condition, Pageable pageable);
}
