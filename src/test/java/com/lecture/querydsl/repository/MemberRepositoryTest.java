package com.lecture.querydsl.repository;

import com.lecture.querydsl.domain.Member;
import com.lecture.querydsl.domain.Team;
import com.lecture.querydsl.dto.MemberSearchCondition;
import com.lecture.querydsl.dto.MemberTeamDto;
import com.lecture.querydsl.dto.TeamStatDto;
import com.querydsl.core.Tuple;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class MemberRepositoryTest {
    
    @Autowired
    EntityManager em;
    
    @Autowired
    MemberRepository memberRepository;
    
    @BeforeEach
    void setUp() {
        // 테스트 데이터 초기화
        Team teamA = new Team("teamA");
        Team teamB = new Team("teamB");
        em.persist(teamA);
        em.persist(teamB);
        
        Member member1 = new Member("member1", 10, teamA);
        Member member2 = new Member("member2", 20, teamA);
        Member member3 = new Member("member3", 30, teamB);
        Member member4 = new Member("member4", 40, teamB);
        
        em.persist(member1);
        em.persist(member2);
        em.persist(member3);
        em.persist(member4);
        
        em.flush();
        em.clear();
    }
    
    @Test
    @DisplayName("기본 조회 - 사용자명으로 검색")
    void findByUsername() {
        Member findMember = memberRepository.findByUsername("member1");
        
        assertThat(findMember.getUsername()).isEqualTo("member1");
        assertThat(findMember.getAge()).isEqualTo(10);
    }
    
    @Test
    @DisplayName("기본 조회 - 나이가 큰 회원 조회")
    void findByAgeGreaterThan() {
        List<Member> result = memberRepository.findByAgeGreaterThan(25);
        
        assertThat(result).hasSize(2);
        assertThat(result).extracting("username")
            .containsExactly("member3", "member4");
    }
    
    @Test
    @DisplayName("동적 쿼리 - 모든 조건 있음")
    void searchMemberWithAllConditions() {
        MemberSearchCondition condition = new MemberSearchCondition();
        condition.setUsername("member");
        condition.setTeamName("teamA");
        condition.setAgeGoe(10);
        condition.setAgeLoe(20);
        
        List<Member> result = memberRepository.searchMember(condition);
        
        assertThat(result).hasSize(2);
    }
    
    @Test
    @DisplayName("동적 쿼리 - DTO 조회")
    void searchMemberTeam() {
        MemberSearchCondition condition = new MemberSearchCondition();
        condition.setTeamName("teamA");
        
        List<MemberTeamDto> result = memberRepository.searchMemberTeam(condition);
        
        assertThat(result).hasSize(2);
        assertThat(result).extracting("teamName")
            .containsExactly("teamA", "teamA");
    }
    
    @Test
    @DisplayName("페이징 조회")
    void searchPageSimple() {
        MemberSearchCondition condition = new MemberSearchCondition();
        PageRequest pageRequest = PageRequest.of(0, 2);
        
        Page<MemberTeamDto> result = memberRepository.searchPageSimple(condition, pageRequest);
        
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(4);
    }
    
    @Test
    @DisplayName("Fetch Join - N+1 문제 해결")
    void findWithTeamFetchJoin() {
        em.flush();
        em.clear();
        
        List<Member> members = memberRepository.findWithTeamFetchJoin();
        
        // 팀 정보가 즉시 로딩되었는지 확인
        for (Member member : members) {
            System.out.println("member = " + member.getUsername() + 
                             ", team = " + member.getTeam().getName());
        }
    }
    
    @Test
    @DisplayName("집계 함수 - DTO 조회")
    void getTeamStatisticsDto() {
        List<TeamStatDto> result = memberRepository.getTeamStatisticsDto();
        
        assertThat(result).hasSize(2);
        for (TeamStatDto dto : result) {
            System.out.println("team = " + dto.getTeamName() + 
                             ", count = " + dto.getMemberCount() +
                             ", avgAge = " + dto.getAvgAge());
        }
    }
    
    @Test
    @DisplayName("서브쿼리 - 평균 나이보다 많은 회원")
    void findOlderThanAverage() {
        List<Member> result = memberRepository.findOlderThanAverage();
        
        // 평균: (10+20+30+40)/4 = 25
        assertThat(result).hasSize(2);
        assertThat(result).extracting("age")
            .containsExactly(30, 40);
    }
    
    @Test
    @DisplayName("벌크 연산 - 나이 일괄 증가")
    void bulkAgePlus() {
        long count = memberRepository.bulkAgePlus(30);
        
        assertThat(count).isEqualTo(2); // member1(10), member2(20)
        
        // 벌크 연산 후 영속성 컨텍스트를 초기화해야 함
        em.flush();
        em.clear();
        
        Member member1 = memberRepository.findByUsername("member1");
        assertThat(member1.getAge()).isEqualTo(11);
    }
}
