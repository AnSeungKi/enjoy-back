# Enjoy Travel - Backend

Spring Boot 3 + JPA + PostgreSQL 기반 백엔드 API 서버.

## 기술 스택
- Spring Boot 3.4 (Java 17)
- Spring Data JPA (Hibernate)
- PostgreSQL 16
- Spring Security + JWT
- SpringDoc OpenAPI (Swagger)
- Gradle (Kotlin DSL)
- Docker

## 프로젝트 구조
- `src/main/java/com/enjoy/api/global/` — 공통 설정, 보안, 예외
- `src/main/java/com/enjoy/api/domain/auth/` — 인증 (회원가입, 로그인)
- `src/main/java/com/enjoy/api/domain/user/` — 사용자
- `src/main/java/com/enjoy/api/domain/trip/` — 여행 CRUD
- `src/main/java/com/enjoy/api/domain/comment/` — 댓글
- `docs/` — DDL, 테이블 설계서

## 실행
```bash
./gradlew bootRun                  # 로컬 실행
docker-compose up -d db            # DB만 실행
docker-compose --profile dev up    # Docker 전체 실행
```

## API 문서
http://localhost:8080/api/docs
