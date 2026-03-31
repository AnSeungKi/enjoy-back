# Enjoy Travel - DDL (PostgreSQL 16)

> 실행 순서대로 정렬되어 있습니다. (의존성 순서 반영)

---

## 1. users

```sql
CREATE TABLE users (
    id          VARCHAR(36)     PRIMARY KEY,
    email       VARCHAR(255)    NOT NULL,
    password    VARCHAR(255)    NOT NULL,
    name        VARCHAR(50)     NOT NULL,
    avatar      VARCHAR(500),
    bio         VARCHAR(500),
    role        VARCHAR(20)     NOT NULL DEFAULT 'USER',
    status      VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW(),

    CONSTRAINT uk_users_email UNIQUE (email)
);
```

---

## 2. trips

```sql
CREATE TABLE trips (
    id           VARCHAR(36)     PRIMARY KEY,
    title        VARCHAR(100)    NOT NULL,
    description  VARCHAR(2000)   NOT NULL,
    cover_image  VARCHAR(500),
    country      VARCHAR(100)    NOT NULL,
    city         VARCHAR(100)    NOT NULL,
    latitude     DOUBLE PRECISION,
    longitude    DOUBLE PRECISION,
    start_date   DATE            NOT NULL,
    end_date     DATE            NOT NULL,
    is_public    BOOLEAN         NOT NULL DEFAULT TRUE,
    likes_count  INTEGER         NOT NULL DEFAULT 0,
    views_count  INTEGER         NOT NULL DEFAULT 0,
    author_id    VARCHAR(36)     NOT NULL,
    created_at   TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP       NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_trips_author FOREIGN KEY (author_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_trips_author_id  ON trips (author_id);
CREATE INDEX idx_trips_country    ON trips (country);
CREATE INDEX idx_trips_is_public  ON trips (is_public);
CREATE INDEX idx_trips_created_at ON trips (created_at DESC);
```

---

## 3. trip_days

```sql
CREATE TABLE trip_days (
    id          VARCHAR(36)     PRIMARY KEY,
    day_number  INTEGER         NOT NULL,
    date        DATE            NOT NULL,
    title       VARCHAR(100),
    memo        VARCHAR(1000),
    trip_id     VARCHAR(36)     NOT NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_trip_days_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    CONSTRAINT uk_trip_days_trip_day UNIQUE (trip_id, day_number)
);

CREATE INDEX idx_trip_days_trip_id ON trip_days (trip_id);
```

---

## 4. trip_places

```sql
CREATE TABLE trip_places (
    id           VARCHAR(36)       PRIMARY KEY,
    name         VARCHAR(200)      NOT NULL,
    description  VARCHAR(1000),
    address      VARCHAR(500),
    latitude     DOUBLE PRECISION,
    longitude    DOUBLE PRECISION,
    category     VARCHAR(30)       NOT NULL,
    order_index  INTEGER           NOT NULL DEFAULT 0,
    start_time   TIME,
    end_time     TIME,
    cost         DECIMAL(12, 2),
    currency     VARCHAR(10)       DEFAULT 'KRW',
    photo_url    VARCHAR(500),
    trip_day_id  VARCHAR(36)       NOT NULL,
    created_at   TIMESTAMP         NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP         NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_trip_places_day FOREIGN KEY (trip_day_id) REFERENCES trip_days (id) ON DELETE CASCADE,
    CONSTRAINT chk_trip_places_category CHECK (
        category IN ('ACCOMMODATION', 'RESTAURANT', 'ATTRACTION', 'TRANSPORT', 'SHOPPING', 'ACTIVITY', 'OTHER')
    )
);

CREATE INDEX idx_trip_places_trip_day_id ON trip_places (trip_day_id);
```

---

## 5. trip_tags

```sql
CREATE TABLE trip_tags (
    trip_id  VARCHAR(36)  NOT NULL,
    tag      VARCHAR(50)  NOT NULL,

    CONSTRAINT fk_trip_tags_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE
);

CREATE INDEX idx_trip_tags_trip_id ON trip_tags (trip_id);
```

---

## 6. trip_likes

```sql
CREATE TABLE trip_likes (
    id          VARCHAR(36)  PRIMARY KEY,
    user_id     VARCHAR(36)  NOT NULL,
    trip_id     VARCHAR(36)  NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_trip_likes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_trip_likes_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    CONSTRAINT uk_trip_likes_user_trip UNIQUE (user_id, trip_id)
);
```

---

## 7. trip_comments

```sql
CREATE TABLE trip_comments (
    id          VARCHAR(36)    PRIMARY KEY,
    content     VARCHAR(1000)  NOT NULL,
    user_id     VARCHAR(36)    NOT NULL,
    trip_id     VARCHAR(36)    NOT NULL,
    parent_id   VARCHAR(36),
    created_at  TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_comments_user   FOREIGN KEY (user_id)   REFERENCES users (id)         ON DELETE CASCADE,
    CONSTRAINT fk_comments_trip   FOREIGN KEY (trip_id)   REFERENCES trips (id)         ON DELETE CASCADE,
    CONSTRAINT fk_comments_parent FOREIGN KEY (parent_id) REFERENCES trip_comments (id) ON DELETE CASCADE
);

CREATE INDEX idx_comments_trip_id ON trip_comments (trip_id);
CREATE INDEX idx_comments_user_id ON trip_comments (user_id);
```

---

## 전체 DROP (역순)

```sql
DROP TABLE IF EXISTS trip_comments CASCADE;
DROP TABLE IF EXISTS trip_likes    CASCADE;
DROP TABLE IF EXISTS trip_tags     CASCADE;
DROP TABLE IF EXISTS trip_places   CASCADE;
DROP TABLE IF EXISTS trip_days     CASCADE;
DROP TABLE IF EXISTS trips         CASCADE;
DROP TABLE IF EXISTS users         CASCADE;
```

---

## 참고

- JPA `ddl-auto: update`를 사용하면 Entity 기반으로 자동 생성되지만, 프로덕션에서는 이 DDL을 직접 실행하거나 Flyway/Liquibase로 마이그레이션 관리를 권장합니다.
- 모든 FK에 `ON DELETE CASCADE` 적용 — 부모 삭제 시 자식도 함께 삭제.
- `category` 필드는 CHECK 제약으로 허용 값을 제한합니다.
