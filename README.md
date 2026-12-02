# 🍰 오늘의 디저트 (Today's Dessert)

> **취향별 디저트 탐색 및 즐겨찾기·댓글 소통 웹 애플리케이션**  
> 1학년 정적 웹 프로젝트(HTML/CSS/JS)를 **Spring Boot MVC · Spring Security · Spring Data JPA** 기반의 동적 웹 서비스로 고도화한 **Spring Framework Term Project**입니다.

---

## 👤 프로젝트 정보
| 항목 | 내용 |
| :--- | :--- |
| **프로젝트 명** | 오늘의 디저트 (Today's Dessert) |
| **과목명 / 지도교수** | 프레임워크 실습 / 민경주 교수님 |
| **학과 / 학년** | 인공지능소프트웨어과 / 2학년 |
| **학번 / 성명** | 2501110224 / 현혜수 |
| **Git Repository** | https://github.com/hyunhyesoo/SpringFrameworkTermProject |

---

## 🛠 기술 스택 (Tech Stack)
- **Backend**: Java 17, Spring Boot 4.1.0, Spring Web MVC, Spring Security (`BCryptPasswordEncoder`), Spring Data JPA (Hibernate ORM)
- **Frontend**: Thymeleaf, HTML5, CSS3, JavaScript (ES6+), jQuery 3.7, Bootstrap 5 (인증 폼)
- **Database**: H2 Database (파일 모드: `jdbc:h2:file:./data/todaysdessert`, `ddl-auto=update`)
- **Build & Tools**: Gradle, IntelliJ IDEA, Git / GitHub

---

## ✨ 주요 구현 기능

### 1. 취향·알레르기 맞춤형 디저트 탐색 및 시즌 큐레이션
- **6대 정규 카테고리 탐색 (`/category`, `/search`)**: `케이크&타르트`, `베이글&샌드위치`, `베이커리&구움과자`, `빙수&파르페`, `아이스크림&요거트`, `음료` 등 총 57종 디저트 DB 구축
- **다중 상세 필터 (`/filter`)**: 맛·온도·계절 조건을 모두 만족하는 **AND 조건 검색** 및 11대 알레르기 유발 가능 성분(우유, 계란, 밀, 대두, 견과류 등) **엄격 제외** 기능 제공
- **월별 시즌 테마 큐레이션 (`/home`, `/month`)**: 시즌별 대표 디저트·음료 큐레이션 및 메인 추천 디저트·UI 컬러 테마 연동 (11월 포근한 고구마 / 7월 복숭아 피크닉)

### 2. Spring Security 기반 회원가입 및 로그인 인증 (`/signup`, `/login`)
- `BCryptPasswordEncoder`를 통한 비밀번호 단방향 암호화 저장
- 비로그인 상태에서 즐겨찾기·댓글·마이페이지 접근 시 로그인 화면으로 안내 및 인증 세션 발급

### 3. 디저트 즐겨찾기 영속화 (`is_selected` 1/0 토글) (`/detail`, `/favorite`)
- 상세 페이지의 별(`★`) 아이콘 클릭 시 DB `favorite` 테이블의 `is_selected` 상태값을 `1`(선택) 또는 `0`(해제)으로 즉시 갱신
- 마이페이지(`/favorite` '먹고 싶어요! 목록')에서 로그인 회원의 `is_selected = 1` 항목만 조회 및 선택 삭제(`0`으로 변경) 동기화

### 4. 실시간 댓글 CRUD 및 인기 디저트 TOP 5 집계
- **댓글 CRUD**: 디저트별 댓글 조회·작성 및 작성자 본인 검증 후 **해당 댓글창 내 바로 수정**(인라인 수정)·삭제 지원
- **인기 디저트 TOP 5**: 회원당 1회 `추천하기` 제한 검증 및 상세 조회수(`view_count`)를 합산해 좌측 사이드바 및 홈 화면 인기 순위 실시간 반영
- **최근 본 디저트 위젯**: 우측 사이드바에서 최근 조회한 디저트로 빠른 이동 지원

---

## 🗄 데이터베이스 설계 (ERD 4대 정규화 테이블)
- **`member`**: 회원 계정 및 인증 정보 (`member_id`, `username`, `password`, `nickname`, `role`)
- **`dessert`**: 디저트 기준 정보 (`dessert_id`, `name`, `category`, `image_url`, `description`, `price`, `calories`, `allergy`, `tags`, `view_count`, `like_count`)
- **`favorite`**: 회원-디저트 즐겨찾기 상태 (`favorite_id`, `member_id` [FK], `dessert_id` [FK], `is_selected`, `updated_at`)
- **`comment`**: 디저트별 리뷰 댓글 (`comment_id`, `member_id` [FK], `dessert_id` [FK], `content`, `created_at`, `updated_at`)

---

## 📁 패키지 구조
```text
src/main/java/kr/ac/kopo/hhs/todaysdessert
├── config        # SecurityConfig, GlobalMemberAdvice, DataInitializer, ImageRenameInitializer
├── controller    # ViewController, LoginController, FavoriteController, CommentController
├── domain        # Member, Dessert, Favorite, Comment (JPA Entity)
├── repository    # MemberRepository, DessertJpaRepository, FavoriteRepository, CommentJpaRepository
└── service       # MemberService, DessertService, FavoriteService, CommentService(Impl)
```

---

## ▶ 실행 방법 (How to Run)
> **별도의 DB 설치나 SQL 실행이 필요하지 않습니다.**  
> 서버 실행 시 `Spring Data JPA (ddl-auto=update)`가 테이블을 자동 생성하고, `DataInitializer`가 초기 디저트 데이터를 자동으로 적재합니다.

1. 저장소 클론
   ```bash
   git clone https://github.com/hyunhyesoo/SpringFrameworkTermProject.git
   ```
2. IntelliJ IDEA에서 프로젝트 열기 후 `TodaysDessertApplication` 실행 (또는 `./gradlew bootRun`)
3. 브라우저 접속
   - 서비스 메인: `http://localhost:8080`
   - H2 웹 콘솔: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/todaysdessert`)
