package com.lecture.querydsl.repository;

import com.lecture.querydsl.domain.QCategory;
import com.lecture.querydsl.domain.QProduct;
import com.lecture.querydsl.dto.ProductDto;
import com.lecture.querydsl.dto.ProductSearchCondition;
import com.lecture.querydsl.dto.QProductDto;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.lecture.querydsl.domain.QCategory.category;
import static com.lecture.querydsl.domain.QProduct.product;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryCustomImpl implements ProductRepositoryCustom {
    
    private final JPAQueryFactory queryFactory;
    
    @Override
    public Page<ProductDto> searchProducts(ProductSearchCondition condition, Pageable pageable) {
        // 데이터 조회
        List<ProductDto> content = queryFactory
            .select(new QProductDto(
                product.id,
                product.name,
                product.price,
                product.stock,
                category.name,
                product.createdAt
            ))
            .from(product)
            .leftJoin(product.category, category)
            .where(
                nameContains(condition.getName()),
                categoryNameEq(condition.getCategoryName()),
                priceGoe(condition.getMinPrice()),
                priceLoe(condition.getMaxPrice()),
                inStockFilter(condition.getInStockOnly())
            )
            .offset(pageable.getOffset())
            .limit(pageable.getPageSize())
            .orderBy(product.createdAt.desc())  // 최신순 정렬
            .fetch();
        
        // count 쿼리 최적화 (조인 제거)
        JPAQuery<Long> countQuery = queryFactory
            .select(product.count())
            .from(product)
            .where(
                nameContains(condition.getName()),
                priceGoe(condition.getMinPrice()),
                priceLoe(condition.getMaxPrice()),
                inStockFilter(condition.getInStockOnly())
            );
        
        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }
    
    // 조건 메서드들
    private BooleanExpression nameContains(String name) {
        return name != null ? product.name.contains(name) : null;
    }
    
    private BooleanExpression categoryNameEq(String categoryName) {
        return categoryName != null ? category.name.eq(categoryName) : null;
    }
    
    private BooleanExpression priceGoe(Integer minPrice) {
        return minPrice != null ? product.price.goe(minPrice) : null;
    }
    
    private BooleanExpression priceLoe(Integer maxPrice) {
        return maxPrice != null ? product.price.loe(maxPrice) : null;
    }
    
    private BooleanExpression inStockFilter(Boolean inStockOnly) {
        return (inStockOnly != null && inStockOnly) ? product.stock.gt(0) : null;
    }
}
