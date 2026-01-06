package com.lecture.querydsl.dto;

import lombok.Data;

@Data
public class ProductSearchCondition {
    private String name;
    private String categoryName;
    private Integer minPrice;
    private Integer maxPrice;
    private Boolean inStockOnly;
}
