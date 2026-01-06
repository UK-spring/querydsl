package com.lecture.querydsl.repository;

import com.lecture.querydsl.domain.Member;
import com.lecture.querydsl.domain.QMember;
import com.lecture.querydsl.domain.QTeam;
import com.lecture.querydsl.dto.*;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.lecture.querydsl.domain.QMember.member;
import static com.lecture.querydsl.domain.QTeam.team;

@Repository
@RequiredArgsConstructor
public class MemberRepositoryCustomImpl implements MemberRepositoryCustom {
    
    private final JPAQueryFactory queryFactory;
    
    // 기본 조회 - 단건
    @Override
    public Member findByUsername(String username) {
        return queryFactory
            .selectFrom(member)
            .where(member.username.eq(username))
            .fetchOne();
    }
    
    // 기본 조회 - 리스트
    @Override
    public List<Member> findByAgeGreaterThan(int age) {
        return queryFactory
            .selectFrom(member)
            .where(member.age.gt(age))
            .orderBy(member.username.asc())
            .fetch();
    }
    
    // 페이징
    @Override
    public Page<Member> findByAgeWithPaging(int age, Pageable pageable) {
        List<Member> content = queryFactory
            .selectFrom(member)
            .where(member.age.gt(age))
            .offset(pageable.getOffset())
            .limit(pageable.getPageSize())
            .fetch();
        
        Long total = queryFactory
            .select(member.count())
            .from(member)
            .where(member.age.gt(age))
            .fetchOne();
        
        return new PageImpl<>(content, pageable, total);
    }
    
    // 동적 쿼리 - BooleanExpression 방식 (권장)
    @Override
    public List<Member> searchMember(MemberSearchCondition condition) {
        return queryFactory
            .selectFrom(member)
            .leftJoin(member.team, team)
            .where(
                usernameContains(condition.getUsername()),
                teamNameEq(condition.getTeamName()),
                ageGoe(condition.getAgeGoe()),
                ageLoe(condition.getAgeLoe())
            )
            .fetch();
    }
    
    // 동적 쿼리 - DTO 조회
    @Override
    public List<MemberTeamDto> searchMemberTeam(MemberSearchCondition condition) {
        return queryFactory
            .select(new QMemberTeamDto(
                member.id,
                member.username,
                member.age,
                team.name
            ))
            .from(member)
            .leftJoin(member.team, team)
            .where(
                usernameContains(condition.getUsername()),
                teamNameEq(condition.getTeamName()),
                ageGoe(condition.getAgeGoe()),
                ageLoe(condition.getAgeLoe())
            )
            .fetch();
    }
    
    // BooleanExpression 조건 메서드들
    private BooleanExpression usernameContains(String username) {
        return username != null ? member.username.contains(username) : null;
    }
    
    private BooleanExpression teamNameEq(String teamName) {
        return teamName != null ? team.name.eq(teamName) : null;
    }
    
    private BooleanExpression ageGoe(Integer age) {
        return age != null ? member.age.goe(age) : null;
    }
    
    private BooleanExpression ageLoe(Integer age) {
        return age != null ? member.age.loe(age) : null;
    }
    
    // 조건 조합 예시
    private BooleanExpression ageRange(Integer ageGoe, Integer ageLoe) {
        if (ageGoe == null && ageLoe == null) {
            return null;
        }
        BooleanExpression result = null;
        if (ageGoe != null) {
            result = member.age.goe(ageGoe);
        }
        if (ageLoe != null) {
            result = result != null ? result.and(member.age.loe(ageLoe)) : member.age.loe(ageLoe);
        }
        return result;
    }
    
    // 페이징 - Simple
    @Override
    public Page<MemberTeamDto> searchPageSimple(MemberSearchCondition condition, Pageable pageable) {
        List<MemberTeamDto> content = queryFactory
            .select(new QMemberTeamDto(
                member.id,
                member.username,
                member.age,
                team.name
            ))
            .from(member)
            .leftJoin(member.team, team)
            .where(
                usernameContains(condition.getUsername()),
                teamNameEq(condition.getTeamName()),
                ageGoe(condition.getAgeGoe()),
                ageLoe(condition.getAgeLoe())
            )
            .offset(pageable.getOffset())
            .limit(pageable.getPageSize())
            .fetch();
        
        Long total = queryFactory
            .select(member.count())
            .from(member)
            .leftJoin(member.team, team)
            .where(
                usernameContains(condition.getUsername()),
                teamNameEq(condition.getTeamName()),
                ageGoe(condition.getAgeGoe()),
                ageLoe(condition.getAgeLoe())
            )
            .fetchOne();
        
        return new PageImpl<>(content, pageable, total);
    }
    
    // 페이징 - Complex (count 쿼리 최적화)
    @Override
    public Page<MemberTeamDto> searchPageComplex(MemberSearchCondition condition, Pageable pageable) {
        // 데이터 조회
        List<MemberTeamDto> content = queryFactory
            .select(new QMemberTeamDto(
                member.id,
                member.username,
                member.age,
                team.name
            ))
            .from(member)
            .leftJoin(member.team, team)
            .where(
                usernameContains(condition.getUsername()),
                teamNameEq(condition.getTeamName()),
                ageGoe(condition.getAgeGoe()),
                ageLoe(condition.getAgeLoe())
            )
            .offset(pageable.getOffset())
            .limit(pageable.getPageSize())
            .fetch();
        
        // count 쿼리 - 조인 없이 최적화
        JPAQuery<Long> countQuery = queryFactory
            .select(member.count())
            .from(member)
            .where(
                usernameContains(condition.getUsername()),
                ageGoe(condition.getAgeGoe()),
                ageLoe(condition.getAgeLoe())
            );
        
        // PageableExecutionUtils 사용 (스마트한 count 쿼리 실행)
        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }
    
    // JOIN - 기본
    @Override
    public List<Member> findWithTeam() {
        return queryFactory
            .selectFrom(member)
            .join(member.team, team)
            .where(team.name.eq("teamA"))
            .fetch();
    }
    
    // Fetch Join (N+1 문제 해결)
    @Override
    public List<Member> findWithTeamFetchJoin() {
        return queryFactory
            .selectFrom(member)
            .join(member.team, team).fetchJoin()
            .fetch();
    }
    
    // Theta Join (연관관계 없는 조인)
    @Override
    public List<Member> findByUsernameEqualsTeamName() {
        return queryFactory
            .select(member)
            .from(member, team)
            .where(member.username.eq(team.name))
            .fetch();
    }
    
    // 집계 함수 - Tuple
    @Override
    public List<Tuple> getTeamStatistics() {
        return queryFactory
            .select(
                team.name,
                member.count(),
                member.age.avg(),
                member.age.max(),
                member.age.min()
            )
            .from(member)
            .leftJoin(member.team, team)
            .groupBy(team.name)
            .having(member.count().gt(0))
            .fetch();
    }
    
    // 집계 함수 - DTO
    @Override
    public List<TeamStatDto> getTeamStatisticsDto() {
        return queryFactory
            .select(new QTeamStatDto(
                team.name,
                member.count(),
                member.age.avg()
            ))
            .from(member)
            .leftJoin(member.team, team)
            .groupBy(team.name)
            .fetch();
    }
    
    // 서브쿼리 - 평균 나이보다 많은 회원 조회
    @Override
    public List<Member> findOlderThanAverage() {
        QMember memberSub = new QMember("memberSub");
        
        return queryFactory
            .selectFrom(member)
            .where(member.age.gt(
                JPAExpressions
                    .select(memberSub.age.avg())
                    .from(memberSub)
            ))
            .fetch();
    }
    
    // Case-When - 나이 카테고리 추가
    @Override
    public List<Member> findWithAgeCategory() {
        return queryFactory
            .selectFrom(member)
            .fetch();
    }
    
    // 벌크 연산 - 나이 일괄 증가
    @Override
    public long bulkAgePlus(int age) {
        long count = queryFactory
            .update(member)
            .set(member.age, member.age.add(1))
            .where(member.age.lt(age))
            .execute();
        
        // 벌크 연산 후 영속성 컨텍스트 초기화 필요!
        // em.flush();
        // em.clear();
        
        return count;
    }
}
