# QueryDSL 강의 실습 프로젝트

## 📖 프로젝트 소개

이 프로젝트는 QueryDSL 강의 자료의 모든 예시 코드를 포함한 실습용 Spring Boot 프로젝트입니다.

## 🛠 기술 스택

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- QueryDSL 5.0.0
- H2 Database
- Lombok
- Gradle

## 📁 프로젝트 구조

```
src/main/java/com/lecture/querydsl/
├── config/              # 설정 클래스
│   ├── QueryDslConfig   # QueryDSL 설정
│   └── InitData         # 초기 데이터 로딩
├── domain/              # 엔티티
│   ├── Member
│   ├── Team
│   ├── Product
│   └── Category
├── dto/                 # DTO 클래스
│   ├── MemberSearchCondition
│   ├── MemberTeamDto
│   ├── TeamStatDto
│   ├── ProductSearchCondition
│   └── ProductDto
├── repository/          # Repository
│   ├── MemberRepository (+ Custom)
│   ├── TeamRepository
│   ├── ProductRepository (+ Custom)
│   └── CategoryRepository
└── controller/          # REST API Controller
    ├── MemberController
    └── ProductController
```

## 🚀 실행 방법

### 방법 1: Gradle 명령어 사용

```bash
# 1. Q클래스 생성 및 빌드
gradle clean build

# 2. 애플리케이션 실행
gradle bootRun
```

Q클래스는 `build/generated/querydsl` 디렉토리에 생성됩니다.

### 방법 2: IDE 사용 (IntelliJ IDEA 권장)

1. **프로젝트 열기**
   - `File` → `Open` → 프로젝트 폴더 선택

2. **Gradle 새로고침**
   - Gradle 탭 → 새로고침 버튼 클릭
   - 또는 `build.gradle` 우클릭 → `Reload Gradle Project`

3. **Q클래스 생성**
   - Gradle 탭 → `Tasks` → `build` → `build` 더블클릭
   - 또는 터미널에서 `gradle build`

4. **애플리케이션 실행**
   - `QuerydslLectureApplication` 클래스 우클릭 → `Run`
   - 또는 `Shift + F10`

### ✅ 정상 실행 확인

```
Started QuerydslLectureApplication in X.XXX seconds
```

메시지가 나오면 성공!

### 3. H2 콘솔 접속

- URL: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:testdb
- Username: sa
- Password: (비어있음)

## 📚 구현된 주요 기능

### 1. 기본 CRUD
- ✅ 단건 조회 (`findByUsername`)
- ✅ 리스트 조회 (`findByAgeGreaterThan`)
- ✅ 페이징 조회 (`findByAgeWithPaging`)

### 2. 동적 쿼리
- ✅ BooleanExpression 방식 (`searchMember`)
- ✅ 조건 재사용 및 조합
- ✅ DTO 직접 조회 (`searchMemberTeam`)

### 3. JOIN
- ✅ 기본 JOIN (`findWithTeam`)
- ✅ Fetch Join - N+1 해결 (`findWithTeamFetchJoin`)
- ✅ Theta Join (`findByUsernameEqualsTeamName`)

### 4. 페이징 최적화
- ✅ Simple 페이징 (`searchPageSimple`)
- ✅ Complex 페이징 - count 쿼리 최적화 (`searchPageComplex`)
- ✅ PageableExecutionUtils 활용

### 5. 집계 함수
- ✅ 그룹화 및 집계 (`getTeamStatistics`)
- ✅ DTO 조회 (`getTeamStatisticsDto`)

### 6. 고급 기능
- ✅ 서브쿼리 (`findOlderThanAverage`)
- ✅ 벌크 연산 (`bulkAgePlus`)

### 7. 실습 과제 구현
- ✅ 상품 검색 API (`ProductRepository`)
  - 상품명 검색
  - 카테고리 필터링
  - 가격 범위 필터링
  - 재고 필터링
  - 페이징 처리

## 🧪 테스트 실행

```bash
./gradlew test
```

모든 기능에 대한 단위 테스트가 포함되어 있습니다.

## 📡 API 엔드포인트

### Member API

**회원 검색**
```
GET /api/members/search?username=member&teamName=teamA&ageGoe=10&ageLoe=30
```

**회원 검색 (페이징)**
```
GET /api/members/search/page?teamName=teamA&page=0&size=10
```

### Product API

**상품 검색**
```
GET /api/products/search?name=노트북&categoryName=전자제품&minPrice=100000&maxPrice=2000000&inStockOnly=true&page=0&size=10
```

## 💡 핵심 학습 포인트

### 1. BooleanExpression 패턴
```java
private BooleanExpression usernameContains(String username) {
    return username != null ? member.username.contains(username) : null;
}
```
- null이면 조건 무시
- 조건 재사용 및 조합 가능

### 2. @QueryProjection
```java
@QueryProjection
public MemberTeamDto(Long memberId, String username, int age, String teamName) {
    // ...
}
```
- 컴파일 타임 검증
- 타입 안전성 보장

### 3. 페이징 최적화
```java
return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
```
- 불필요한 count 쿼리 생략
- count 쿼리에서 조인 제거

### 4. Fetch Join
```java
.join(member.team, team).fetchJoin()
```
- N+1 문제 해결
- 연관 엔티티 즉시 로딩

## 🎯 면접 대비 체크리스트

- [ ] QueryDSL이 무엇인지 설명할 수 있다
- [ ] JPQL과의 차이점을 설명할 수 있다
- [ ] BooleanExpression으로 동적 쿼리를 작성할 수 있다
- [ ] Fetch Join을 사용할 수 있다
- [ ] DTO 직접 조회를 구현할 수 있다
- [ ] 페이징 성능 최적화 방법을 안다
- [ ] N+1 문제 해결 방법을 안다
- [ ] 벌크 연산의 주의사항을 안다

## 📝 추가 학습 내용 (면접관 관점)

강의 자료에 추가로 포함하면 좋을 내용:

### 1. 서브쿼리
- JPAExpressions 사용법
- 서브쿼리의 한계점 (from절 서브쿼리 불가)

### 2. Case-When 구문
```java
.select(
    new CaseBuilder()
        .when(member.age.lt(20)).then("청소년")
        .when(member.age.lt(30)).then("청년")
        .otherwise("성인")
)
```

### 3. 벌크 연산 주의사항
```java
// 벌크 연산 후 영속성 컨텍스트 초기화 필수!
em.flush();
em.clear();
```

### 4. 성능 최적화 팁
- exist 쿼리 대신 count 사용
- cross join 회피
- 필요한 컬럼만 조회 (DTO 프로젝션)

## 📚 참고 자료

- [QueryDSL 공식 문서](http://querydsl.com/)
- [Spring Data JPA 문서](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)

## 📄 라이선스

본 프로젝트는 교육 목적으로 자유롭게 사용 가능합니다.
