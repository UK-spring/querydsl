package com.lecture.querydsl.config;

import com.lecture.querydsl.domain.Category;
import com.lecture.querydsl.domain.Member;
import com.lecture.querydsl.domain.Product;
import com.lecture.querydsl.domain.Team;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Profile("!test")  // 테스트 환경에서는 실행하지 않음
public class InitData {
    
    private final InitService initService;
    
    @PostConstruct
    public void init() {
        initService.initMemberAndTeam();
        initService.initProductAndCategory();
    }
    
    @Component
    @Transactional
    @RequiredArgsConstructor
    static class InitService {
        
        private final EntityManager em;
        
        public void initMemberAndTeam() {
            // 팀 생성
            Team teamA = new Team("teamA");
            Team teamB = new Team("teamB");
            em.persist(teamA);
            em.persist(teamB);
            
            // 회원 생성
            for (int i = 0; i < 100; i++) {
                Team selectedTeam = i % 2 == 0 ? teamA : teamB;
                Member member = new Member("member" + i, i, selectedTeam);
                em.persist(member);
            }
        }
        
        public void initProductAndCategory() {
            // 카테고리 생성
            Category electronics = new Category("전자제품");
            Category fashion = new Category("패션");
            Category food = new Category("식품");
            em.persist(electronics);
            em.persist(fashion);
            em.persist(food);
            
            // 상품 생성
            em.persist(new Product("노트북", 1500000, 10, electronics));
            em.persist(new Product("스마트폰", 1200000, 20, electronics));
            em.persist(new Product("태블릿", 800000, 0, electronics));  // 재고 없음
            em.persist(new Product("티셔츠", 30000, 100, fashion));
            em.persist(new Product("청바지", 80000, 50, fashion));
            em.persist(new Product("초콜릿", 5000, 200, food));
        }
    }
}
