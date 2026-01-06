package com.lecture.querydsl.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class ProductDto {
    private Long id;
    private String name;
    private int price;
    private int stock;
    private String categoryName;
    private LocalDateTime createdAt;
    
    @QueryProjection
    public ProductDto(Long id, String name, int price, int stock, 
                     String categoryName, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.categoryName = categoryName;
        this.createdAt = createdAt;
    }
}
