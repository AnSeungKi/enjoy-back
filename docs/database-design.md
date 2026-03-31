# Enjoy Travel - Database Design

## ERD 개요

여행 일정 관리 및 공유 서비스를 위한 데이터베이스 설계.
PostgreSQL 16 기반, JPA/Hibernate로 매핑.

---

## 테이블 목록

| # | 테이블명 | 설명 | 주요 관계 |
|---|---------|------|----------|
| 1 | `users` | 사용자 계정 | trips, likes, comments 소유 |
| 2 | `trips` | 여행 일정 | user → trip (1:N) |
| 3 | `trip_days` | 여행 일별 일정 | trip → day (1:N) |
| 4 | `trip_places` | 일별 방문 장소 | day → place (1:N) |
| 5 | `trip_tags` | 여행 태그 | trip 태그 (ElementCollection) |
| 6 | `trip_likes` | 좋아요 | user ↔ trip (M:N) |
| 7 | `trip_comments` | 댓글 | user → comment, trip → comment |

---

## 1. users (사용자)

| 컬럼 | 타입 | 제약조건 | 설명 |
|------|------|---------|------|
| `id` | `VARCHAR(36)` | PK, UUID | 사용자 ID |
| `email` | `VARCHAR(255)` | UNIQUE, NOT NULL | 이메일 (로그인 ID) |
| `password` | `VARCHAR(255)` | NOT NULL | bcrypt 해시 |
| `name` | `VARCHAR(50)` | NOT NULL | 닉네임 |
| `avatar` | `VARCHAR(500)` | NULLABLE | 프로필 이미지 URL |
| `bio` | `VARCHAR(500)` | NULLABLE | 자기소개 |
| `role` | `VARCHAR(20)` | NOT NULL, DEFAULT 'USER' | USER / ADMIN |
| `status` | `VARCHAR(20)` | NOT NULL, DEFAULT 'ACTIVE' | ACTIVE / INACTIVE |
| `created_at` | `TIMESTAMP` | NOT NULL | 가입일 |
| `updated_at` | `TIMESTAMP` | NOT NULL | 수정일 |

**인덱스:**
- `uk_users_email` — UNIQUE (email)

---

## 2. trips (여행 일정)

| 컬럼 | 타입 | 제약조건 | 설명 |
|------|------|---------|------|
| `id` | `VARCHAR(36)` | PK, UUID | 여행 ID |
| `title` | `VARCHAR(100)` | NOT NULL | 여행 제목 |
| `description` | `VARCHAR(2000)` | NOT NULL | 여행 설명 |
| `cover_image` | `VARCHAR(500)` | NULLABLE | 커버 이미지 URL |
| `country` | `VARCHAR(100)` | NOT NULL | 국가 |
| `city` | `VARCHAR(100)` | NOT NULL | 도시 |
| `latitude` | `DOUBLE` | NULLABLE | 위도 |
| `longitude` | `DOUBLE` | NULLABLE | 경도 |
| `start_date` | `DATE` | NOT NULL | 출발일 |
| `end_date` | `DATE` | NOT NULL | 도착일 |
| `is_public` | `BOOLEAN` | NOT NULL, DEFAULT true | 공개 여부 |
| `likes_count` | `INTEGER` | NOT NULL, DEFAULT 0 | 좋아요 수 (비정규화) |
| `views_count` | `INTEGER` | NOT NULL, DEFAULT 0 | 조회수 (비정규화) |
| `author_id` | `VARCHAR(36)` | FK → users.id, NOT NULL | 작성자 |
| `created_at` | `TIMESTAMP` | NOT NULL | 생성일 |
| `updated_at` | `TIMESTAMP` | NOT NULL | 수정일 |

**인덱스:**
- `idx_trips_author_id` — (author_id)
- `idx_trips_country` — (country)
- `idx_trips_is_public` — (is_public)
- `idx_trips_created_at` — (created_at DESC)

---

## 3. trip_days (일별 일정)

| 컬럼 | 타입 | 제약조건 | 설명 |
|------|------|---------|------|
| `id` | `VARCHAR(36)` | PK, UUID | 일정 ID |
| `day_number` | `INTEGER` | NOT NULL | 몇 번째 날 (1, 2, 3...) |
| `date` | `DATE` | NOT NULL | 해당 날짜 |
| `title` | `VARCHAR(100)` | NULLABLE | 일차 제목 (예: "시부야 탐방") |
| `memo` | `VARCHAR(1000)` | NULLABLE | 메모 |
| `trip_id` | `VARCHAR(36)` | FK → trips.id, NOT NULL | 소속 여행 |
| `created_at` | `TIMESTAMP` | NOT NULL | 생성일 |
| `updated_at` | `TIMESTAMP` | NOT NULL | 수정일 |

**인덱스:**
- `idx_trip_days_trip_id` — (trip_id)

**제약:**
- `UNIQUE(trip_id, day_number)` — 같은 여행 내 day_number 중복 방지

---

## 4. trip_places (방문 장소)

| 컬럼 | 타입 | 제약조건 | 설명 |
|------|------|---------|------|
| `id` | `VARCHAR(36)` | PK, UUID | 장소 ID |
| `name` | `VARCHAR(200)` | NOT NULL | 장소명 |
| `description` | `VARCHAR(1000)` | NULLABLE | 장소 설명 |
| `address` | `VARCHAR(500)` | NULLABLE | 주소 |
| `latitude` | `DOUBLE` | NULLABLE | 위도 |
| `longitude` | `DOUBLE` | NULLABLE | 경도 |
| `category` | `VARCHAR(30)` | NOT NULL | ACCOMMODATION / RESTAURANT / ATTRACTION / TRANSPORT / SHOPPING / ACTIVITY / OTHER |
| `order_index` | `INTEGER` | NOT NULL, DEFAULT 0 | 순서 |
| `start_time` | `TIME` | NULLABLE | 방문 시작 시간 |
| `end_time` | `TIME` | NULLABLE | 방문 종료 시간 |
| `cost` | `DECIMAL(12,2)` | NULLABLE | 비용 |
| `currency` | `VARCHAR(10)` | NULLABLE, DEFAULT 'KRW' | 통화 |
| `photo_url` | `VARCHAR(500)` | NULLABLE | 사진 URL |
| `trip_day_id` | `VARCHAR(36)` | FK → trip_days.id, NOT NULL | 소속 일차 |
| `created_at` | `TIMESTAMP` | NOT NULL | 생성일 |
| `updated_at` | `TIMESTAMP` | NOT NULL | 수정일 |

**인덱스:**
- `idx_trip_places_trip_day_id` — (trip_day_id)

---

## 5. trip_tags (태그)

| 컬럼 | 타입 | 제약조건 | 설명 |
|------|------|---------|------|
| `trip_id` | `VARCHAR(36)` | FK → trips.id, NOT NULL | 여행 ID |
| `tag` | `VARCHAR(50)` | NOT NULL | 태그명 |

**JPA:** `@ElementCollection` + `@CollectionTable`로 매핑

---

## 6. trip_likes (좋아요)

| 컬럼 | 타입 | 제약조건 | 설명 |
|------|------|---------|------|
| `id` | `VARCHAR(36)` | PK, UUID | ID |
| `user_id` | `VARCHAR(36)` | FK → users.id, NOT NULL | 좋아요 누른 사용자 |
| `trip_id` | `VARCHAR(36)` | FK → trips.id, NOT NULL | 대상 여행 |
| `created_at` | `TIMESTAMP` | NOT NULL | 생성일 |

**제약:**
- `UNIQUE(user_id, trip_id)` — 중복 좋아요 방지

---

## 7. trip_comments (댓글)

| 컬럼 | 타입 | 제약조건 | 설명 |
|------|------|---------|------|
| `id` | `VARCHAR(36)` | PK, UUID | 댓글 ID |
| `content` | `VARCHAR(1000)` | NOT NULL | 댓글 내용 |
| `user_id` | `VARCHAR(36)` | FK → users.id, NOT NULL | 작성자 |
| `trip_id` | `VARCHAR(36)` | FK → trips.id, NOT NULL | 대상 여행 |
| `parent_id` | `VARCHAR(36)` | FK → trip_comments.id, NULLABLE | 부모 댓글 (대댓글) |
| `created_at` | `TIMESTAMP` | NOT NULL | 생성일 |
| `updated_at` | `TIMESTAMP` | NOT NULL | 수정일 |

**인덱스:**
- `idx_comments_trip_id` — (trip_id)
- `idx_comments_user_id` — (user_id)

---

## 관계 다이어그램

```
users ─────────┐
  │             │
  │ 1:N         │ 1:N
  ▼             ▼
trips       trip_comments
  │  │          ▲
  │  │          │ (self-ref: parent_id)
  │  │
  │  ├── 1:N ── trip_days
  │  │              │
  │  │              └── 1:N ── trip_places
  │  │
  │  ├── ElementCollection ── trip_tags
  │  │
  │  └── M:N (via trip_likes) ── users
```

## 비정규화 필드

성능을 위해 아래 필드는 비정규화로 관리한다:
- `trips.likes_count` — trip_likes 테이블의 COUNT 캐싱
- `trips.views_count` — 조회 시마다 증가

좋아요 추가/삭제 시 Service 레이어에서 `likes_count`를 동기화한다.
