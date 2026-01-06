package com.lecture.querydsl.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TeamStatDto {
    private String teamName;
    private Long memberCount;
    private Double avgAge;
    
    @QueryProjection
    public TeamStatDto(String teamName, Long memberCount, Double avgAge) {
        this.teamName = teamName;
        this.memberCount = memberCount;
        this.avgAge = avgAge;
    }
}
