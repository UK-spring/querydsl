package com.lecture.querydsl.dto;

import lombok.Data;

@Data
public class MemberSearchCondition {
    private String username;
    private String teamName;
    private Integer ageGoe; // age greater or equal
    private Integer ageLoe; // age less or equal
}
