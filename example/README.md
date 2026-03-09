# SEMINAR-ASSIGNMENT-BACKEND 
- 작성일 : 26.03.09
- 작성자 : NDY (노도연)

### 기존 세미나로 만든 것과 달리 과제물 전용 Post.java 와 레포지트리 그리고 핸들러 추가 
✅ Hello와 다른 점
HelloPost테이블명example_helloexample_post필드name, emailtitle, content, author검색id만id + title like + content like

# Seminar Assignment Backend — Spring Boot

> `RestfulJpaRepository` 기반의 **CRUD + Search REST API**  
> Spring Boot 3 · Spring Data JPA · u2ware · Maven · Java 17

---

## 프로젝트 구조

```
src/main/java/com/ubisam/semina/
├── Application.java                    # 메인 진입점
├── ApplicationApiConfig.java           # API 전역 설정
│
├── api/                                # API 레이어 (라우트 자동 생성)
│   ├── helloes/
│   │   ├── HelloHandler.java           # CRUD 이벤트 핸들러
│   │   └── HelloRepository.java        # RestfulJpaRepository 상속
│   ├── posts/
│   │   ├── PostHandler.java            # CRUD 이벤트 핸들러
│   │   └── PostRepository.java         # RestfulJpaRepository 상속
│   └── worlds/
│       └── WorldRepository.java
│
└── domain/                             # 도메인 레이어 (JPA 엔티티)
    ├── Hello.java
    ├── Post.java                       # title, content, author
    └── World.java
```

---

## 아키텍처 핵심 개념

### 기존 방식 vs u2ware 방식

| 구분 | 기존 (@RestController) | u2ware (RestfulJpaRepository) |
|---|---|---|
| Controller | 직접 작성 필요 | ❌ 불필요 (자동 생성) |
| Service | 직접 작성 필요 | ❌ 불필요 (자동 생성) |
| Repository | JpaRepository 상속 | RestfulJpaRepository 상속 |
| 이벤트 처리 | 서비스 레이어에서 직접 | `@RepositoryEventHandler` |
| 코드량 | 많음 | 적음 ✅ |

### Handler 이벤트 흐름

```
HTTP 요청
    │
    ▼
@HandleBeforeCreate   →  생성 전  (데이터 검증 / 강제 세팅)
@HandleAfterCreate    →  생성 후  (Auditing / 알림)
@HandleBeforeRead     →  조회 전  (검색 조건 동적 쿼리 구성)
@HandleBeforeSave     →  수정 전  (데이터 검증)
@HandleBeforeDelete   →  삭제 전  (삭제 권한 체크)
    │
    ▼
DB (JPA / Hibernate)
```

---

## Post API 명세

`PostRepository`만 정의하면 아래 URL이 **자동으로** 생성됩니다.

| Method | URL | 설명 | Request Body |
|---|---|---|---|
| `GET` | `/posts` | 전체 목록 조회 | — |
| `GET` | `/posts/{id}` | 단건 조회 | — |
| `GET` | `/posts?keyword=검색어` | 키워드 검색 (제목 + 내용) | — |
| `POST` | `/posts` | 게시글 생성 | `{ title, content, author }` |
| `PUT` | `/posts/{id}` | 게시글 수정 | `{ title, content, author }` |
| `DELETE` | `/posts/{id}` | 게시글 삭제 | — |

### 요청 예시

```json
// POST /posts
{
  "title": "Spring Boot 시작하기",
  "content": "Spring Boot는 Java 기반의 웹 프레임워크입니다.",
  "author": "홍길동"
}
```

### 검색 예시

```
GET /posts?keyword=JPA
→ title 또는 content에 'JPA'가 포함된 게시글 반환
```

---

## Post 도메인 설계

```java
// domain/Post.java
@Entity
@Table(name = "example_post")
public class Post {
    @Id @GeneratedValue
    private Long id;

    private String title;    // 제목
    private String content;  // 내용
    private String author;   // 작성자

    @Transient
    private String keyword;  // 검색어 (DB 저장 안됨)

    @Transient
    private Long postId;     // 조건 검색용 ID (DB 저장 안됨)
}
```

---

## 검색 쿼리 동작 방식

```java
// api/posts/PostHandler.java — beforeSearch
JpaSpecificationBuilder<Post> query = JpaSpecificationBuilder.of(Post.class);
query.where()
    .and().eq("id", post.getPostId())        // ID 일치
    .and().like("title", post.getKeyword())  // 제목 포함
    .and().like("content", post.getKeyword()) // 내용 포함
    .build(spec);
```

> `keyword` 파라미터로 요청 시 `title LIKE %keyword%` OR `content LIKE %keyword%` 쿼리 자동 생성

---

## 실행 방법

```bash
# 1. 의존성 설치 및 빌드
./mvnw clean install

# 2. 개발 서버 실행 (HSQLDB 인메모리)
./mvnw spring-boot:run

# 3. MySQL 사용 시 application.properties 수정
spring.datasource.url=jdbc:mysql://localhost:3306/seminar
spring.datasource.username=root
spring.datasource.password=your_password
```

---

## Vue 프론트엔드 연동

`frontend1/src/services/postService.ts` 수정:

```ts
// 1. Mock 해제
const USE_MOCK = false

// 2. baseURL을 /posts 로 변경 (api prefix 없음)
```

`vite.config.mts` 프록시 확인:

```ts
proxy: {
  '/posts': {
    target: 'http://localhost:8080',
    changeOrigin: true,
  }
}
```

---

## Commit Convention

```
feat:     새로운 기능 추가
fix:      버그 수정
refactor: 코드 리팩토링
docs:     문서 수정
chore:    빌드 설정 변경
```

### 예시
```
feat: Add Post entity, repository, and handler

- Add Post.java entity with title, content, author fields
- Add PostRepository extending RestfulJpaRepository
- Add PostHandler with CRUD event handling
- Add keyword search by title and content in beforeSearch
```