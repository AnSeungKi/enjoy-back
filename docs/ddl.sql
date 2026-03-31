-- =============================================
-- Enjoy Travel DDL - PostgreSQL 16
-- =============================================

-- 기존 테이블 삭제 (역순)
DROP TABLE IF EXISTS trip_comments CASCADE;
DROP TABLE IF EXISTS trip_likes    CASCADE;
DROP TABLE IF EXISTS trip_tags     CASCADE;
DROP TABLE IF EXISTS trip_places   CASCADE;
DROP TABLE IF EXISTS trip_days     CASCADE;
DROP TABLE IF EXISTS trips         CASCADE;
DROP TABLE IF EXISTS users         CASCADE;

-- ===================
-- 1. users (사용자)
-- 서비스 이용자 계정 정보를 관리하는 테이블
-- ===================
CREATE TABLE users (
    id          VARCHAR(36)     PRIMARY KEY,                    -- 사용자 고유 ID (UUID)
    email       VARCHAR(255)    NOT NULL,                       -- 로그인 이메일
    password    VARCHAR(255)    NOT NULL,                       -- 비밀번호 (bcrypt 해시)
    name        VARCHAR(50)     NOT NULL,                       -- 닉네임
    avatar      VARCHAR(500),                                   -- 프로필 이미지 URL
    bio         VARCHAR(500),                                   -- 자기소개
    role        VARCHAR(20)     NOT NULL DEFAULT 'USER',        -- 권한 (USER / ADMIN)
    status      VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',      -- 상태 (ACTIVE / INACTIVE)
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),         -- 가입일
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW(),         -- 정보 수정일
    CONSTRAINT uk_users_email UNIQUE (email)
);

COMMENT ON TABLE  users             IS '사용자 계정';
COMMENT ON COLUMN users.id          IS '사용자 고유 ID (UUID)';
COMMENT ON COLUMN users.email       IS '로그인 이메일 (유니크)';
COMMENT ON COLUMN users.password    IS '비밀번호 (bcrypt 해시 저장)';
COMMENT ON COLUMN users.name        IS '닉네임';
COMMENT ON COLUMN users.avatar      IS '프로필 이미지 URL';
COMMENT ON COLUMN users.bio         IS '자기소개';
COMMENT ON COLUMN users.role        IS '권한: USER(일반), ADMIN(관리자)';
COMMENT ON COLUMN users.status      IS '상태: ACTIVE(활성), INACTIVE(비활성)';
COMMENT ON COLUMN users.created_at  IS '가입일';
COMMENT ON COLUMN users.updated_at  IS '정보 수정일';

-- ===================
-- 2. trips (여행 일정)
-- 사용자가 생성한 여행 일정 정보를 관리하는 테이블
-- ===================
CREATE TABLE trips (
    id           VARCHAR(36)       PRIMARY KEY,                 -- 여행 고유 ID (UUID)
    title        VARCHAR(100)      NOT NULL,                    -- 여행 제목
    description  VARCHAR(2000)     NOT NULL,                    -- 여행 설명
    cover_image  VARCHAR(500),                                  -- 커버 이미지 URL
    country      VARCHAR(100)      NOT NULL,                    -- 국가
    city         VARCHAR(100)      NOT NULL,                    -- 도시
    latitude     DOUBLE PRECISION,                              -- 위도 (지도 표시용)
    longitude    DOUBLE PRECISION,                              -- 경도 (지도 표시용)
    start_date   DATE              NOT NULL,                    -- 여행 출발일
    end_date     DATE              NOT NULL,                    -- 여행 도착일
    is_public    BOOLEAN           NOT NULL DEFAULT TRUE,       -- 공개 여부 (true: 공개, false: 비공개)
    likes_count  INTEGER           NOT NULL DEFAULT 0,          -- 좋아요 수 (비정규화, 성능용)
    views_count  INTEGER           NOT NULL DEFAULT 0,          -- 조회수 (비정규화, 성능용)
    author_id    VARCHAR(36)       NOT NULL,                    -- 작성자 ID (FK → users)
    created_at   TIMESTAMP         NOT NULL DEFAULT NOW(),      -- 생성일
    updated_at   TIMESTAMP         NOT NULL DEFAULT NOW(),      -- 수정일
    CONSTRAINT fk_trips_author FOREIGN KEY (author_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_trips_author_id  ON trips (author_id);
CREATE INDEX idx_trips_country    ON trips (country);
CREATE INDEX idx_trips_is_public  ON trips (is_public);
CREATE INDEX idx_trips_created_at ON trips (created_at DESC);

COMMENT ON TABLE  trips              IS '여행 일정';
COMMENT ON COLUMN trips.id           IS '여행 고유 ID (UUID)';
COMMENT ON COLUMN trips.title        IS '여행 제목 (최대 100자)';
COMMENT ON COLUMN trips.description  IS '여행 설명 (최대 2000자)';
COMMENT ON COLUMN trips.cover_image  IS '커버 이미지 URL';
COMMENT ON COLUMN trips.country      IS '여행 국가';
COMMENT ON COLUMN trips.city         IS '여행 도시';
COMMENT ON COLUMN trips.latitude     IS '위도 (지도 마커 표시용)';
COMMENT ON COLUMN trips.longitude    IS '경도 (지도 마커 표시용)';
COMMENT ON COLUMN trips.start_date   IS '여행 출발일';
COMMENT ON COLUMN trips.end_date     IS '여행 도착일';
COMMENT ON COLUMN trips.is_public    IS '공개 여부 (true: 전체공개, false: 나만보기)';
COMMENT ON COLUMN trips.likes_count  IS '좋아요 수 (trip_likes COUNT 캐싱)';
COMMENT ON COLUMN trips.views_count  IS '조회수 (상세 조회 시 자동 증가)';
COMMENT ON COLUMN trips.author_id    IS '작성자 ID (FK → users.id)';
COMMENT ON COLUMN trips.created_at   IS '생성일';
COMMENT ON COLUMN trips.updated_at   IS '수정일';

-- ===================
-- 3. trip_days (일별 일정)
-- 여행 내 각 날짜별 일정을 관리하는 테이블
-- ===================
CREATE TABLE trip_days (
    id          VARCHAR(36)     PRIMARY KEY,                    -- 일차 고유 ID (UUID)
    day_number  INTEGER         NOT NULL,                       -- 몇 번째 날 (1, 2, 3...)
    date        DATE            NOT NULL,                       -- 해당 날짜
    title       VARCHAR(100),                                   -- 일차 제목 (예: "시부야 탐방")
    memo        VARCHAR(1000),                                  -- 메모
    trip_id     VARCHAR(36)     NOT NULL,                       -- 소속 여행 ID (FK → trips)
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),         -- 생성일
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW(),         -- 수정일
    CONSTRAINT fk_trip_days_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    CONSTRAINT uk_trip_days_trip_day UNIQUE (trip_id, day_number)
);

CREATE INDEX idx_trip_days_trip_id ON trip_days (trip_id);

COMMENT ON TABLE  trip_days             IS '여행 일별 일정';
COMMENT ON COLUMN trip_days.id          IS '일차 고유 ID (UUID)';
COMMENT ON COLUMN trip_days.day_number  IS '몇 번째 날 (1부터 시작, 여행 내 유니크)';
COMMENT ON COLUMN trip_days.date        IS '해당 날짜';
COMMENT ON COLUMN trip_days.title       IS '일차 제목 (예: "시부야 탐방")';
COMMENT ON COLUMN trip_days.memo        IS '일차 메모';
COMMENT ON COLUMN trip_days.trip_id     IS '소속 여행 ID (FK → trips.id)';
COMMENT ON COLUMN trip_days.created_at  IS '생성일';
COMMENT ON COLUMN trip_days.updated_at  IS '수정일';

-- ===================
-- 4. trip_places (방문 장소)
-- 일별 일정 내 방문할 장소 정보를 관리하는 테이블
-- ===================
CREATE TABLE trip_places (
    id           VARCHAR(36)       PRIMARY KEY,                 -- 장소 고유 ID (UUID)
    name         VARCHAR(200)      NOT NULL,                    -- 장소명
    description  VARCHAR(1000),                                 -- 장소 설명
    address      VARCHAR(500),                                  -- 주소
    latitude     DOUBLE PRECISION,                              -- 위도
    longitude    DOUBLE PRECISION,                              -- 경도
    category     VARCHAR(30)       NOT NULL,                    -- 장소 유형
    order_index  INTEGER           NOT NULL DEFAULT 0,          -- 방문 순서 (0부터)
    start_time   TIME,                                          -- 방문 시작 시간
    end_time     TIME,                                          -- 방문 종료 시간
    cost         DECIMAL(12, 2),                                -- 예상/실제 비용
    currency     VARCHAR(10)       DEFAULT 'KRW',               -- 통화 (KRW, USD, JPY 등)
    photo_url    VARCHAR(500),                                  -- 장소 사진 URL
    trip_day_id  VARCHAR(36)       NOT NULL,                    -- 소속 일차 ID (FK → trip_days)
    created_at   TIMESTAMP         NOT NULL DEFAULT NOW(),      -- 생성일
    updated_at   TIMESTAMP         NOT NULL DEFAULT NOW(),      -- 수정일
    CONSTRAINT fk_trip_places_day FOREIGN KEY (trip_day_id) REFERENCES trip_days (id) ON DELETE CASCADE,
    CONSTRAINT chk_trip_places_category CHECK (category IN ('ACCOMMODATION','RESTAURANT','ATTRACTION','TRANSPORT','SHOPPING','ACTIVITY','OTHER'))
);

CREATE INDEX idx_trip_places_trip_day_id ON trip_places (trip_day_id);

COMMENT ON TABLE  trip_places              IS '방문 장소';
COMMENT ON COLUMN trip_places.id           IS '장소 고유 ID (UUID)';
COMMENT ON COLUMN trip_places.name         IS '장소명';
COMMENT ON COLUMN trip_places.description  IS '장소 설명/후기';
COMMENT ON COLUMN trip_places.address      IS '주소';
COMMENT ON COLUMN trip_places.latitude     IS '위도 (지도 표시용)';
COMMENT ON COLUMN trip_places.longitude    IS '경도 (지도 표시용)';
COMMENT ON COLUMN trip_places.category     IS '장소 유형: ACCOMMODATION(숙소), RESTAURANT(맛집), ATTRACTION(관광지), TRANSPORT(교통), SHOPPING(쇼핑), ACTIVITY(액티비티), OTHER(기타)';
COMMENT ON COLUMN trip_places.order_index  IS '일차 내 방문 순서 (0부터 시작)';
COMMENT ON COLUMN trip_places.start_time   IS '방문 시작 시간';
COMMENT ON COLUMN trip_places.end_time     IS '방문 종료 시간';
COMMENT ON COLUMN trip_places.cost         IS '예상/실제 비용';
COMMENT ON COLUMN trip_places.currency     IS '통화 코드 (KRW, USD, JPY 등)';
COMMENT ON COLUMN trip_places.photo_url    IS '장소 사진 URL';
COMMENT ON COLUMN trip_places.trip_day_id  IS '소속 일차 ID (FK → trip_days.id)';
COMMENT ON COLUMN trip_places.created_at   IS '생성일';
COMMENT ON COLUMN trip_places.updated_at   IS '수정일';

-- ===================
-- 5. trip_tags (여행 태그)
-- 여행에 붙는 태그를 관리하는 테이블 (JPA @ElementCollection)
-- ===================
CREATE TABLE trip_tags (
    trip_id  VARCHAR(36)  NOT NULL,                             -- 여행 ID (FK → trips)
    tag      VARCHAR(50)  NOT NULL,                             -- 태그명 (예: "맛집", "힐링", "쇼핑")
    CONSTRAINT fk_trip_tags_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE
);

CREATE INDEX idx_trip_tags_trip_id ON trip_tags (trip_id);

COMMENT ON TABLE  trip_tags          IS '여행 태그';
COMMENT ON COLUMN trip_tags.trip_id  IS '여행 ID (FK → trips.id)';
COMMENT ON COLUMN trip_tags.tag      IS '태그명 (예: 맛집, 힐링, 쇼핑)';

-- ===================
-- 6. trip_likes (좋아요)
-- 사용자가 여행에 누른 좋아요를 관리하는 테이블
-- 한 사용자가 같은 여행에 중복 좋아요 불가 (UNIQUE 제약)
-- ===================
CREATE TABLE trip_likes (
    id          VARCHAR(36)  PRIMARY KEY,                       -- 좋아요 고유 ID (UUID)
    user_id     VARCHAR(36)  NOT NULL,                          -- 좋아요 누른 사용자 ID (FK → users)
    trip_id     VARCHAR(36)  NOT NULL,                          -- 대상 여행 ID (FK → trips)
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),            -- 좋아요 누른 시간
    CONSTRAINT fk_trip_likes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_trip_likes_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    CONSTRAINT uk_trip_likes_user_trip UNIQUE (user_id, trip_id)
);

COMMENT ON TABLE  trip_likes             IS '여행 좋아요';
COMMENT ON COLUMN trip_likes.id          IS '좋아요 고유 ID (UUID)';
COMMENT ON COLUMN trip_likes.user_id     IS '좋아요 누른 사용자 ID (FK → users.id)';
COMMENT ON COLUMN trip_likes.trip_id     IS '대상 여행 ID (FK → trips.id)';
COMMENT ON COLUMN trip_likes.created_at  IS '좋아요 누른 시간';

-- ===================
-- 7. trip_comments (댓글)
-- 여행 일정에 달리는 댓글을 관리하는 테이블
-- parent_id를 통해 대댓글(답글) 구조 지원
-- ===================
CREATE TABLE trip_comments (
    id          VARCHAR(36)    PRIMARY KEY,                     -- 댓글 고유 ID (UUID)
    content     VARCHAR(1000)  NOT NULL,                        -- 댓글 내용
    user_id     VARCHAR(36)    NOT NULL,                        -- 작성자 ID (FK → users)
    trip_id     VARCHAR(36)    NOT NULL,                        -- 대상 여행 ID (FK → trips)
    parent_id   VARCHAR(36),                                    -- 부모 댓글 ID (NULL이면 최상위 댓글, 값이 있으면 대댓글)
    created_at  TIMESTAMP      NOT NULL DEFAULT NOW(),          -- 작성일
    updated_at  TIMESTAMP      NOT NULL DEFAULT NOW(),          -- 수정일
    CONSTRAINT fk_comments_user   FOREIGN KEY (user_id)   REFERENCES users (id)         ON DELETE CASCADE,
    CONSTRAINT fk_comments_trip   FOREIGN KEY (trip_id)   REFERENCES trips (id)         ON DELETE CASCADE,
    CONSTRAINT fk_comments_parent FOREIGN KEY (parent_id) REFERENCES trip_comments (id) ON DELETE CASCADE
);

CREATE INDEX idx_comments_trip_id ON trip_comments (trip_id);
CREATE INDEX idx_comments_user_id ON trip_comments (user_id);

COMMENT ON TABLE  trip_comments             IS '여행 댓글';
COMMENT ON COLUMN trip_comments.id          IS '댓글 고유 ID (UUID)';
COMMENT ON COLUMN trip_comments.content     IS '댓글 내용 (최대 1000자)';
COMMENT ON COLUMN trip_comments.user_id     IS '작성자 ID (FK → users.id)';
COMMENT ON COLUMN trip_comments.trip_id     IS '대상 여행 ID (FK → trips.id)';
COMMENT ON COLUMN trip_comments.parent_id   IS '부모 댓글 ID (NULL: 최상위 댓글, 값: 대댓글)';
COMMENT ON COLUMN trip_comments.created_at  IS '작성일';
COMMENT ON COLUMN trip_comments.updated_at  IS '수정일';
