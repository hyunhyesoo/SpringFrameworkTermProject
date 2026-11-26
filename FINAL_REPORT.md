# SPRING FRAMEWORK TERM PROJECT | 최종 결과 보고서
**오늘의 디저트 (Today's Dessert)**  
*1학년 정적 웹 프로젝트의 Spring Boot MVC & Spring Data JPA 기반 동적 웹 고도화*

| 항목 | 내용 |
| :--- | :--- |
| **프로젝트 주제** | 취향별 디저트 탐색 및 즐겨찾기·댓글 소통 웹 애플리케이션 |
| **프로젝트 명** | 오늘의 디저트 (Today's Dessert) |
| **Git Repository** | https://github.com/hyunhyesoo/SpringFrameworkTermProject |
| **과목명 / 지도교수** | 프레임워크 실습 / 민경주 교수님 |
| **학과 / 학년** | 인공지능소프트웨어과 / 2학년 |
| **학번 / 성명** | 2501110224 / 현혜수 |

---

## 01 프로젝트 개요

### 1.1. 주제 선정 배경
1학년 과정에서 HTML, CSS, JavaScript만을 이용해 구현했던 정적 웹페이지 '오늘의 디저트'는 화면 디자인과 카테고리별 디저트 탐색 기능을 갖추고 있었으나, 서버와 데이터베이스가 연동되지 않아 브라우저를 새로고침하거나 기기를 변경하면 사용자가 남긴 리뷰(댓글)나 관심 디저트(즐겨찾기) 데이터가 유지되지 않는 한계가 있었다. 이에 Spring Boot MVC 프레임워크와 Spring Data JPA를 도입하여, 사용자 취향 및 알레르기 조건에 맞는 디저트를 정교하게 탐색·추천하고 사용자 계정별로 즐겨찾기 선택 상태를 영속 관리하며 디저트 상세 페이지에서 실시간으로 소통할 수 있는 동적 웹 서비스로 고도화하였다.

### 1.2. 프로젝트 목적 및 구현 범위
본 프로젝트는 기존 정적 웹사이트의 UI와 파일 구조를 보존하면서 Spring Boot와 Spring Data JPA를 결합하여 다음 핵심 기능을 구현하였다.
* **취향·알레르기 맞춤형 디저트 탐색 및 시즌 큐레이션**: 6대 정규 카테고리(총 57종 디저트 DB 구축), 키워드 검색, 맛·온도·계절 다중 필터(AND 조건) 및 11대 알레르기 유발 가능 성분 엄격 제외 검색과 월별 시즌 테마 큐레이션을 제공함
* **회원 인증 및 개인화**: Spring Security(`BCryptPasswordEncoder`) 기반 회원가입 및 로그인 인증을 도입하여 사용자별 개인화 환경을 제공함
* **디저트 즐겨찾기 영속화**: 관심 있는 디저트의 즐겨찾기 선택(`1`) 및 선택 해제(`0`) 상태를 데이터베이스(`favorite` 테이블)에 저장하여 상세 페이지와 마이페이지(`favorite.html`)에서 영속적으로 동기화·관리함
* **실시간 댓글 커뮤니티 및 인기 TOP 5 집계**: 디저트 상세 페이지(`detail.html`) 내에서 작성자 본인의 리뷰(댓글)를 작성·조회·해당 댓글창 내 수정·삭제(CRUD)할 수 있는 소통 기능과, 회원당 1회 추천하기 및 상세 조회수 기반의 실시간 '오늘의 인기 디저트 TOP 5' 순위 집계 기능을 구현함

---

## 02 시스템 설계 및 개발 환경

### 2.1. 개발 환경 (Development Environment)
| 구분 | 상세 내용 | 비고 |
| :--- | :--- | :--- |
| **OS** | Windows 11 | |
| **Language** | Java 17, HTML5, CSS3, JavaScript (ES6+, jQuery 3.7) | |
| **Backend** | Spring Boot 4.1.0 (Gradle) | Spring Web MVC, Spring Security, Spring Data JPA |
| **Frontend** | Thymeleaf | Bootstrap 5 (인증 폼 스타일링), 반응형 CSS Grid/Flex |
| **Database** | H2 Database (`jdbc:h2:file:./data/todaysdessert`) | Hibernate ORM (`ddl-auto=update`), MySQL 호환 |
| **IDE / Tools** | IntelliJ IDEA, Git / GitHub | 레포지토리: `SpringFrameworkTermProject` |

### 2.2. 시스템 아키텍처 (System Architecture)
본 시스템은 Spring Boot 기반의 계층형 MVC(Layered Architecture) 구조로 설계 및 구현되었으며, 각 계층 간 역할을 명확히 분리하여 유지보수성과 확장성을 확보하였다.

> **[기존 기획서의 '시스템 아키텍처 구조도(System Architecture)' 이미지 그대로 유지]**  
> *(실제 구현된 Controller[View, Login, Favorite, Comment] ➔ Service[Member, Dessert, Favorite, Comment] ➔ Repository[Spring Data JPA] ➔ RDBMS[member, dessert, favorite, comment] 구조와 100% 일치함)*

* **Presentation (View)**: Thymeleaf 템플릿 엔진을 사용하여 서버 데이터를 동적으로 바인딩하며, 기존 페이지(`home`, `month`, `category`, `search`, `filter`, `detail`, `favorite`, `intro`)와 신규 인증 페이지(`login`, `signup`)를 렌더링함
* **Spring Boot Application (Server)**: Spring Security를 통해 인증/인가, 비밀번호 암호화(`BCrypt`) 및 세션을 제어하고, `Controller - Service - Repository` 계층 구조로 비즈니스 로직을 처리함
* **Database**: 관계형 데이터베이스(H2 파일 모드 RDBMS)에 회원(`member`), 디저트(`dessert`), 즐겨찾기(`favorite`), 댓글(`comment`) 데이터를 정규화하여 영구 저장하며, Hibernate(JPA)를 통해 객체-관계 매핑(ORM)을 수행함

---

## 03 데이터베이스 설계 (E-R Diagram)

시스템의 핵심 엔티티인 회원(`member`), 디저트(`dessert`), 즐겨찾기(`favorite`), 댓글(`comment`) 간의 `1:N` 관계를 정규화하여 설계 및 구축하였다.

> **[기존 기획서의 '데이터베이스 개체-관계 다이어그램(E-R Diagram)' 이미지 그대로 유지]**

### 3.1. 엔티티 관계 설명 (Entity Relationship)

#### 1. Member (회원 — `member` 테이블)
* **설명**: 서비스 이용자의 계정 및 인증 정보를 관리하는 엔티티임
* **Primary Key (PK)**: `member_id` (`Long`, Auto Increment)
* **주요 속성**:
  * `username` (`String`, Unique, Not Null): 로그인 시 사용하는 고유 사용자 아이디
  * `password` (`String`, Not Null): `BCryptPasswordEncoder`로 단방향 암호화되어 저장되는 비밀번호
  * `nickname` (`String`, Not Null): 상단 헤더 및 댓글 작성자명에 표시되는 사용자 닉네임
  * `role` (`String`, Not Null): 사용자 권한 구분 (기본값: `ROLE_USER`)

#### 2. Dessert (디저트 — `dessert` 테이블)
* **설명**: 카테고리·필터 탐색, 실시간 인기 TOP 5, 즐겨찾기 및 댓글 기능이 참조하는 디저트 기준 정보 엔티티임 (총 57종 초기 데이터 시딩 및 영속 관리)
* **Primary Key (PK)**: `dessert_id` (`Long`, Auto Increment)
* **주요 속성**:
  * `name` (`String`, Not Null): 디저트 상품명
  * `category` (`String`, Not Null): 6대 정규 카테고리 구분 (`케이크&타르트`, `베이글&샌드위치`, `베이커리&구움과자`, `빙수&파르페`, `아이스크림&요거트`, `음료`)
  * `image_url` (`String`, Nullable): 정적 리소스 영문 이미지 저장 경로 (`imgs/...`)
  * `description` (`String`, TEXT, Nullable): 디저트 상세 설명
  * `price` / `calories` (`Integer`): 예상 가격(원) 및 예상 칼로리(kcal)
  * `allergy` (`String`): 제조 공정 및 레시피상 포함 가능성이 있는 알레르기 유발 성분 (`우유`, `계란`, `밀`, `대두`, `견과류`, `복숭아`, `딸기`, `토마토`, `돼지고기`, `꿀(벌꿀)`, `카페인` 등)
  * `tags` (`String`, TEXT): 상세 필터 매칭용 맛·온도·계절 키워드 태그
  * `view_count` / `like_count` (`Integer`): 상세 페이지 누적 클릭 조회수 및 회원 추천수 (실시간 인기 TOP 5 산출 기준)

#### 3. Favorite (즐겨찾기 — `favorite` 테이블)
* **설명**: 회원과 디저트 간의 다대다(`N:M`) 관계를 `1:N`으로 해소하며, 선택 여부(`1`: 선택, `0`: 선택 해제)를 상태값으로 관리하는 엔티티임
* **Primary Key (PK)**: `favorite_id` (`Long`, Auto Increment)
* **Foreign Key (FK)**:
  * `member_id` (`Long`, Not Null): `N:1` 관계, 즐겨찾기를 선택한 회원 아이디 (`member.member_id` 참조)
  * `dessert_id` (`Long`, Not Null): `N:1` 관계, 대상 디저트 아이디 (`dessert.dessert_id` 참조)
* **주요 속성**:
  * `is_selected` (`Integer`, Not Null): 즐겨찾기 선택 여부 (`1`: 선택 등록, `0`: 선택 해제)
  * `updated_at` (`LocalDateTime`, Not Null): 즐겨찾기 선택/해제 상태 변경 일시

#### 4. Comment (댓글 — `comment` 테이블)
* **설명**: 디저트 상세 페이지에 작성된 리뷰의 작성·조회·수정·삭제(CRUD) 데이터를 저장하는 엔티티임
* **Primary Key (PK)**: `comment_id` (`Long`, Auto Increment)
* **Foreign Key (FK)**:
  * `member_id` (`Long`, Not Null): `N:1` 관계, 댓글 작성자 (`member.member_id` 참조)
  * `dessert_id` (`Long`, Not Null): `N:1` 관계, 댓글이 달린 대상 디저트 (`dessert.dessert_id` 참조)
* **주요 속성**:
  * `content` (`String`, Not Null): 댓글 본문 내용 (최대 500자)
  * `created_at` (`LocalDateTime`, Not Null): 댓글 최초 작성 일시
  * `updated_at` (`LocalDateTime`, Nullable): 댓글 최종 수정 일시 (수정 시 화면에 `(수정됨)` 표시)

---

## 04 시스템 주요 기능 및 흐름

### 4.1. 시스템 실행 흐름도 (System Flowchart)

> **[기존 기획서의 '시스템 실행 흐름도(System Flowchart)' 이미지 그대로 유지]**  
> *(로그인/회원가입 분기 및 실패 알림 `/loginfailed`, 즐겨찾기 `is_selected = 1 / 0` 상태 토글 및 `/favorite` 조회, 상세 페이지 댓글 작성·본인 확인 수정·삭제 흐름이 실제 구현 코드와 100% 일치함)*

* **카테고리·검색·필터 탐색**: 카테고리 페이지(`/category`), 검색 결과 페이지(`/search`), 상세 필터 페이지(`/filter`) 이동 시 서버(`ViewController`, `DessertService`)가 DB의 `dessert` 테이블에서 카테고리별 분류, 키워드 검색, 다중 상세 필터(선택한 맛·온도·계절을 모두 만족하는 **AND 조건** 및 선택한 알레르기 성분이 포함된 메뉴를 **엄격하게 제외**) 결과를 조회하여 렌더링함
* **회원가입 / 로그인**: 사용자가 헤더의 로그인 또는 마이페이지 아이콘을 클릭하여 회원가입(`/signup`) 및 로그인(`/login`)을 진행하며, Spring Security가 `BCrypt` 암호화 비밀번호를 DB의 `member` 테이블과 대조하여 인증 세션을 발급함 (실패 시 `/loginfailed` 안내)
* **디저트 즐겨찾기 (`1/0` 상태 토글)**: 로그인 상태에서 디저트 상세 페이지의 별(`★`) 버튼을 클릭하면 DB의 `favorite` 테이블을 확인하여 미선택(신규 또는 `0`) 상태면 `is_selected = 1`로 저장(선택 등록), 이미 선택됨(`1`) 상태면 `is_selected = 0`으로 갱신(선택 해제) 처리하며, 마이페이지(`/favorite`)에서는 현재 로그인한 회원의 `is_selected = 1`인 항목만 필터링하여 조회함
* **상세 조회 및 댓글 소통 (CRUD)**: 디저트 상세 페이지(`/detail`) 진입 시 해당 디저트의 조회수(`view_count`)가 증가하고 해당 디저트에 달린 댓글 목록을 조회하며, 로그인 후 댓글 작성(`save`) 및 작성자 본인 검증 후 해당 댓글창 내 수정(`save`)·삭제(`delete`)가 실시간 Ajax로 처리됨

---

## 05 대표 실행 화면 캡처 및 설명

### 5.1. 메인 홈 화면 및 월별 시즌 테마 큐레이션 (`/home`, `/month`)
* **[캡처 1] 메인 홈 화면 — 7월 복숭아 피크닉 테마 (핑크 버전)**  
  ![메인 홈 - 복숭아 테마](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_11_shot_1.png)
* **[캡처 2] 메인 홈 화면 — 11월 포근한 고구마 테마 (노란색·브라운 버전)**  
  ![메인 홈 - 고구마 테마](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_15_shot_1.png)
* **[캡처 3] 이달의 테마 페이지 (`/month`) — 7월 복숭아 피크닉 5종 (핑크 버전)**  
  ![이달의 테마 - 복숭아 테마](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_17_shot_1.png)
* **[캡처 4] 이달의 테마 페이지 (`/month`) — 11월 포근한 고구마 5종 (노란색·브라운 버전)**  
  ![이달의 테마 - 고구마 테마](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_19_shot_1.png)
* **화면 설명**: 상단 1단 가로 정렬 통합 네비게이션 바(로고, 중앙 검색창, 홈페이지 소개, 카테고리, 상세 필터 아이콘, 마이페이지 아이콘, 로그인 사용자 닉네임 및 로그아웃 버튼)와 중앙 대형 '이달의 테마' 배너, 좌측 하단 '오늘의 추천 디저트', 중앙 하단 '댓글 이벤트', 우측 '오늘의 인기 디저트 TOP 5'로 구성되어 있다. 계절별 큐레이션 기획에 따라 7월 여름 시즌('복숭아 피크닉' — 파스텔 핑크 테마 및 초코칩 쿠키 추천)과 11월 늦가을·겨울 시즌('포근한 고구마' — 버터 옐로우·카라멜 브라운 테마 및 밤 몽블랑 타르트 추천)으로 메인 배너, 추천 디저트, 전체 UI 컬러 팔레트 및 이달의 테마 페이지(`/month`)의 대표 디저트 3종·어울리는 음료 2종이 유기적으로 전환된다.

### 5.2. 6대 정규 카테고리(3×2 레이아웃) 및 키워드 검색 화면 (`/category`, `/search`)
* **[캡처 5] 6대 정규 카테고리 선택 화면 (`/category` — 3×2 레이아웃 및 원형 라인아트 로고)**  
  ![카테고리 선택 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_21_shot_1.png)
* **[캡처 6] 카테고리별 디저트 검색 결과 화면 (`/search` — 한 줄 5개 정렬)**  
  ![카테고리 검색 결과 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_23_shot_1.png)
* **화면 설명**: 카테고리 선택 화면(`/category`)에서는 `케이크&타르트`, `베이글&샌드위치`, `베이커리&구움과자`, `빙수&파르페`, `아이스크림&요거트`, `음료`의 6대 정규 카테고리가 **3개씩 2줄(3×2 그리드)**로 깔끔하게 배치되어 있으며, 각 카테고리의 특성을 직관적으로 보여주는 원형 라인아트 로고 아이콘이 적용되어 있다. 원하는 카테고리를 클릭하거나 상단 검색창에 키워드를 입력하면 검색 결과 화면(`/search`)으로 이동하며, 중앙 콘텐츠 영역에 한 줄당 5개씩 정돈된 카드 레이아웃으로 디저트 목록이 출력된다.

### 5.3. 다중 상세 필터 (AND 조건 매칭 & 알레르기 유발 성분 엄격 제외) (`/filter`, `/search`)
* **[캡처 7] 다중 상세 필터 선택 화면 (`/filter` — 새콤함 + 차가움(ICE) + 우유 알레르기 선택)**  
  ![다중 상세 필터 선택 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_29_shot_1.png)
* **[캡처 8] 다중 상세 필터 & 알레르기 엄격 제외 검색 결과 화면 (`/search`)**  
  ![다중 상세 필터 검색 결과 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_70_shot_1.png)
* **화면 설명**: 맛(새콤함, 단맛, 고소함 등), 온도/계절 메뉴(차가움 ICE, 따뜻함 HOT, 봄·여름·가을·겨울 메뉴), 알레르기 여부(우유, 계란, 밀, 대두, 견과류, 복숭아, 딸기, 토마토, 돼지고기, 꿀, 카페인 등 11종)에서 최대 3개까지 조합하여 필터링할 수 있다. 선택한 맛과 온도/계절 조건은 **모두 만족(AND 조건)**해야 결과에 포함되며, 알레르기 항목 선택 시 반죽 내 유제품 등 일반 레시피 및 제조 공정상 해당 성분이 포함될 가능성이 있는 메뉴까지 **엄격하게 제외**한 안전한 디저트 목록과 안내 문구를 함께 출력한다.

### 5.4. Spring Security 기반 회원가입 및 로그인 화면 (`/signup`, `/login`)
* **[캡처 9] 회원가입 화면 (`/signup`)**  
  ![회원가입 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_68_shot_1.png)
* **[캡처 10] 로그인 화면 (`/login`)**  
  ![로그인 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_62_shot_1.png)
* **화면 설명**: 비로그인 상태에서 마이페이지 아이콘을 클릭하거나 즐겨찾기·댓글 작성을 시도하면 로그인 화면(`/login`)으로 안내된다. 회원가입(`/signup`) 시 입력한 비밀번호는 `BCryptPasswordEncoder`로 암호화되어 H2 DB의 `member` 테이블에 저장되며, 로그인 성공 시 상단 네비게이션 바 우측에 로그인한 회원의 닉네임(`혜수님`)과 `로그아웃` 버튼이 활성화된다.

### 5.5. 디저트 상세 조회, 즐겨찾기(`is_selected` 1/0 토글), 실시간 댓글 CRUD 및 좌·우측 위젯 (`/detail`, `/favorite`)
* **[캡처 11-1] 디저트 상세 조회 기본 화면 (`/detail` — 상단 로그인 닉네임, 즐겨찾기 별(`★`), 추천하기, 좌측 TOP 5 위젯, 우측 최근 본 디저트 위젯)**  
  ![디저트 상세 조회 기본 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/78e7511f-d0fd-4897-bc64-efcf00f29725/browser_evidence/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/final_step_97.png)
* **[캡처 11-2] 디저트 상세 페이지 — 실시간 댓글 작성·조회 화면 (`/detail` — 작성자 본인 `수정 / 삭제` 버튼 노출)**  
  ![디저트 상세 댓글 작성 및 조회 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/78e7511f-d0fd-4897-bc64-efcf00f29725/browser_evidence/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/final_step_82.png)
* **[캡처 11-3] 디저트 상세 페이지 — 해당 댓글창 내 바로 수정(인라인 수정창 활성화) 화면 (`/detail`)**  
  ![디저트 상세 댓글창 내 수정 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/78e7511f-d0fd-4897-bc64-efcf00f29725/browser_evidence/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/final_step_91.png)
* **[캡처 12] 마이페이지 '먹고 싶어요! 목록' 화면 (`/favorite` — `is_selected = 1` 필터링 조회)**  
  ![마이페이지 먹고 싶어요 목록 화면](C:/Users/AISW-509-192/.gemini/antigravity/brain/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/browser_sandbox/screenshots/step_74_shot_1.png)
* **화면 설명**: 디저트 상세 페이지에서는 예상 칼로리, 예상 가격, 예상 알레르기 유발 가능 성분을 카드 형태로 확인할 수 있다.
  * **즐겨찾기 토글**: 상품명 우측의 별(`★`) 아이콘을 클릭하면 DB `favorite` 테이블의 `is_selected` 상태값이 `1`(선택) 또는 `0`(해제)으로 즉시 갱신되며, 마이페이지(`/favorite` '먹고 싶어요! 목록')에 `is_selected = 1`인 디저트만 동기화되어 출력된다.
  * **실시간 댓글 CRUD 및 댓글창 내 수정**: 하단 댓글 영역에서 로그인한 회원이 리뷰 댓글을 등록할 수 있으며, 작성자 본인에게만 노출되는 `수정` 버튼을 누르면 해당 댓글창에서 바로 내용을 수정하고 저장(`(수정됨)` 표시)하거나 `삭제`할 수 있다.
  * **1인 1회 추천하기 및 좌·우측 사이드바 위젯**: `추천하기` 클릭 시 회원당 디저트별 1회 제한 검증을 거쳐 추천수가 즉시 반영되며, 상세 페이지 누적 클릭 조회수와 합산되어 **좌측 사이드바 위젯의 '인기 디저트 TOP 5'** 순위가 실시간 갱신되고 **우측 사이드바 위젯에는 '최근 본 디저트'** 목록이 기록된다.

### 5.6. H2 Database 실제 테이블 영속 저장 현황 (JPA 영속화 검증)
* **[캡처 13] H2 Database 4대 정규화 테이블(`MEMBER`, `FAVORITE`, `COMMENT`, `DESSERT`) 영속 저장 현황**  
  ![H2 Database 실제 테이블 영속 저장 현황](C:/Users/AISW-509-192/.gemini/antigravity/brain/78e7511f-d0fd-4897-bc64-efcf00f29725/browser_evidence/9f3c39ba-193d-46f9-bb66-9f9dc53f7330/final_step_105.png)
* **화면 설명**: H2 파일 데이터베이스(`jdbc:h2:file:./data/todaysdessert`)에 실제 영속 저장된 4대 정규화 테이블의 실시간 쿼리 결과이다.
  * **`TABLE: MEMBER`**: 가입한 회원의 아이디(`username`), `BCrypt` 해시로 암호화된 비밀번호(`$2a$10$...`), 닉네임(`땅콩`, `혜수`), 권한(`ROLE_USER`)이 안전하게 저장되어 있다.
  * **`TABLE: FAVORITE`**: 회원 번호(`MEMBER_ID`)와 디저트 번호(`DESSERT_ID`)에 대해 즐겨찾기 선택 상태(`IS_SELECTED = 1`)와 변경 일시(`UPDATED_AT`)가 정규화되어 관리된다.
  * **`TABLE: COMMENT`**: 회원이 작성 및 수정한 디저트별 리뷰 댓글 본문(`CONTENT`)과 최종 수정 일시(`UPDATED_AT`)가 영속 저장되어 있다.
  * **`TABLE: DESSERT`**: 각 디저트의 누적 상세 조회수(`VIEW_COUNT`)와 추천수(`LIKE_COUNT`)가 실시간으로 갱신되어 인기 디저트 TOP 5 산출의 근거 데이터로 활용된다.

---

## 06 향후 확장 계획 (Future Expansion Plan)

현재 구축 완료된 취향·알레르기 기반 디저트 탐색 및 회원·즐겨찾기·댓글 JPA 아키텍처를 기반으로, 향후 사용자가 추천받은 디저트를 실제 오프라인에서 구매할 수 있도록 연결하는 **'행정동 기반 동네 디저트 매장 매칭 서비스'**로 다음과 같이 확장 설계할 예정이다.

### 6.1. 행정동 단위 동네 설정 기능
* 당근마켓과 같은 로컬 서비스처럼 시/구/도로명 등 복잡한 전체 주소를 입력받는 대신, 회원가입 및 마이페이지에서 **'행정동 단위(예: 영통동, 보광동, 잠원동)'**만 간편하게 입력·저장하도록 구성하여 사용자 편의성을 높인다.

### 6.2. 동네 판매 매장 매칭 추천 기능
* 사용자가 디저트 상세 페이지(`/detail`)에 진입했을 때, 현재 로그인한 사용자의 설정 지역(`dong`) 정보를 기반으로 **해당 디저트를 실제로 판매 중인 인근 동네 카페·베이커리 매장 목록**을 상세 페이지 하단에 함께 추천한다.

### 6.3. JPA 엔티티 및 리포지토리 확장 설계 (기술적 근거)
1. **`Member` 엔티티 확장**: 기존 `Member` 엔티티(`member` 테이블)에 사용자의 활동 지역을 저장하는 `dong` (`VARCHAR`, 행정동 명칭) 컬럼을 추가한다.
2. **`Store(매장)` 엔티티 신설 및 연관관계 매핑**: 디저트별 판매처 정보(매장명, 행정동 위치 `dong`, 상세 주소, 영업시간 등)를 담는 `Store` 엔티티를 신설하고, `Dessert` 엔티티와 **`@ManyToOne` (`1:N`) 연관관계**로 매핑한다.
3. **Spring Data JPA 조건 조회 쿼리 활용**: `StoreRepository`에 `findByDessertAndDong(Dessert dessert, String dong)` 등의 쿼리 메서드를 정의하여, 별도의 복잡한 SQL 작성 없이도 사용자의 설정 지역(`dong`)과 현재 조회 중인 디저트(`dessert`)에 부합하는 맞춤형 동네 매장을 실시간 필터링하여 출력하도록 확장할 수 있다.
