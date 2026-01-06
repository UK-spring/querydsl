package com.lecture.querydsl.repository;

import com.lecture.querydsl.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
