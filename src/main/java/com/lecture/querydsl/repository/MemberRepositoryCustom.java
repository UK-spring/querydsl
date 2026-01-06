package com.lecture.querydsl.repository;

import com.lecture.querydsl.domain.Member;
import com.lecture.querydsl.dto.MemberSearchCondition;
import com.lecture.querydsl.dto.MemberTeamDto;
import com.lecture.querydsl.dto.TeamStatDto;
import com.querydsl.core.Tuple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MemberRepositoryCustom {
    
    // 기본 조회
    Member findByUsername(String username);
    List<Member> findByAgeGreaterThan(int age);
    
    // 페이징
    Page<Member> findByAgeWithPaging(int age, Pageable pageable);
    
    // 동적 쿼리
    List<Member> searchMember(MemberSearchCondition condition);
    List<MemberTeamDto> searchMemberTeam(MemberSearchCondition condition);
    
    // 페이징 최적화
    Page<MemberTeamDto> searchPageSimple(MemberSearchCondition condition, Pageable pageable);
    Page<MemberTeamDto> searchPageComplex(MemberSearchCondition condition, Pageable pageable);
    
    // JOIN
    List<Member> findWithTeam();
    List<Member> findWithTeamFetchJoin();
    List<Member> findByUsernameEqualsTeamName();
    
    // 집계
    List<Tuple> getTeamStatistics();
    List<TeamStatDto> getTeamStatisticsDto();
    
    // 추가 기능 (서브쿼리, Case-When, 벌크 연산)
    List<Member> findOlderThanAverage();
    List<Member> findWithAgeCategory();
    long bulkAgePlus(int age);
}
