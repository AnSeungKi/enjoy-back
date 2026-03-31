---
name: backend-spring
description: |
  Spring Boot 3 + JPA(Hibernate) + PostgreSQL 기반 백엔드 API 서버를 구축하는 스킬.
  JWT 인증, Swagger 문서화, Docker, Bean Validation, 파일 업로드를 포함한 풀 백엔드 설정.
  REST API 설계, Entity/Repository/Service/Controller 생성, DB 스키마 설계, 인증/인가 구현 시 이 스킬을 사용한다.
  "API 만들어줘", "백엔드 만들어줘", "DB 스키마", "엔드포인트 추가", "인증 구현", "Spring Boot", "JPA", "Entity" 등의 요청에 트리거된다.
---

# Backend Spring Boot Skill

Spring Boot 3 + JPA + PostgreSQL 기반의 백엔드 API 서버를 구축하기 위한 가이드.
Java 17+ 기반이며, 계층형 아키텍처로 견고한 REST API를 제공한다.

## 기술 스택

| 영역 | 기술 | 비고 |
|------|------|------|
| 프레임워크 | Spring Boot 3.x | Spring Web, Spring Data JPA |
| 언어 | Java 17+ | Records 활용 |
| ORM | JPA (Hibernate) | Entity 매핑, JPQL, QueryDSL 선택 |
| DB | PostgreSQL | 메인 데이터베이스 |
| 인증 | Spring Security + JWT | Access/Refresh 토큰 |
| 검증 | Bean Validation (jakarta.validation) | DTO 검증 |
| 문서화 | SpringDoc OpenAPI (Swagger) | OpenAPI 3.0 자동 생성 |
| 빌드 | Gradle (Kotlin DSL) | 권장 (Maven도 가능) |
| 컨테이너 | Docker | multi-stage build |

## 프로젝트 구조

```
src/main/java/com/enjoy/api/
├── EnjoyApplication.java              # 메인 클래스
├── global/                            # 공통 설정 및 유틸
│   ├── config/
│   │   ├── SecurityConfig.java        # Spring Security 설정
│   │   ├── SwaggerConfig.java         # Swagger 설정
│   │   ├── WebConfig.java             # CORS 설정
│   │   └── JpaConfig.java            # JPA Auditing 설정
│   ├── security/
│   │   ├── JwtTokenProvider.java      # JWT 생성/검증
│   │   ├── JwtAuthenticationFilter.java
│   │   └── CustomUserDetails.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── BusinessException.java
│   │   └── ErrorCode.java            # 에러 코드 enum
│   ├── common/
│   │   ├── BaseEntity.java           # 공통 엔티티 (createdAt, updatedAt)
│   │   ├── ApiResponse.java          # 통일된 응답 래퍼
│   │   └── PageResponse.java         # 페이지네이션 응답
│   └── annotation/
│       └── CurrentUser.java          # 현재 사용자 주입 어노테이션
├── domain/
│   ├── auth/
│   │   ├── controller/AuthController.java
│   │   ├── service/AuthService.java
│   │   └── dto/
│   │       ├── LoginRequest.java
│   │       ├── RegisterRequest.java
│   │       └── TokenResponse.java
│   ├── user/
│   │   ├── entity/User.java
│   │   ├── repository/UserRepository.java
│   │   ├── controller/UserController.java
│   │   ├── service/UserService.java
│   │   └── dto/
│   │       ├── UserResponse.java
│   │       └── UserUpdateRequest.java
│   ├── trip/
│   │   ├── entity/
│   │   │   ├── Trip.java
│   │   │   ├── TripDay.java
│   │   │   └── TripPlace.java
│   │   ├── repository/
│   │   │   ├── TripRepository.java
│   │   │   └── TripRepositoryCustom.java  # QueryDSL 또는 커스텀 쿼리
│   │   ├── controller/TripController.java
│   │   ├── service/TripService.java
│   │   └── dto/
│   │       ├── TripCreateRequest.java
│   │       ├── TripUpdateRequest.java
│   │       ├── TripResponse.java
│   │       ├── TripSummaryResponse.java
│   │       └── TripSearchCondition.java
│   └── upload/
│       ├── controller/UploadController.java
│       └── service/UploadService.java
src/main/resources/
├── application.yml
├── application-dev.yml
├── application-prod.yml
Dockerfile
Dockerfile.dev
docker-compose.yml
build.gradle.kts
```

## 아키텍처 원칙

계층형 아키텍처를 따르되, 도메인별로 패키지를 분리한다.

### 계층 구조

```
Controller → Service → Repository → DB
    ↓           ↓
  DTO        Entity
```

- **Controller** — HTTP 요청/응답 처리, Swagger 어노테이션. 비즈니스 로직 없음.
- **Service** — 비즈니스 로직, 트랜잭션 관리. `@Transactional`.
- **Repository** — JPA 인터페이스. Spring Data JPA 메서드 쿼리 + 커스텀 쿼리.
- **Entity** — JPA 엔티티. DB 테이블 매핑.
- **DTO** — 요청/응답 객체. Entity를 직접 노출하지 않는다.

Controller에서 Entity를 직접 반환하지 않는다. 항상 DTO로 변환해서 응답한다. 이유는 Entity의 변경이 API 스펙에 영향을 주는 것을 방지하고, 순환 참조나 N+1 문제를 제어하기 위함이다.

## JPA Entity 설계

### BaseEntity (공통 상위 클래스)

모든 엔티티가 상속받아 생성일/수정일을 자동 관리한다.

```java
// src/main/java/com/enjoy/api/global/common/BaseEntity.java
package com.enjoy.api.global.common;

import jakarta.persistence.*;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.LocalDateTime;

@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

JPA Auditing 활성화:
```java
// src/main/java/com/enjoy/api/global/config/JpaConfig.java
@Configuration
@EnableJpaAuditing
public class JpaConfig {}
```

### Entity 작성 예시

```java
// src/main/java/com/enjoy/api/domain/user/entity/User.java
package com.enjoy.api.domain.user.entity;

import com.enjoy.api.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String name;

    private String avatar;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    private String bio;

    @Builder
    public User(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.role = Role.USER;
        this.status = Status.ACTIVE;
    }

    public void updateProfile(String name, String bio, String avatar) {
        if (name != null) this.name = name;
        if (bio != null) this.bio = bio;
        if (avatar != null) this.avatar = avatar;
    }

    public enum Role { USER, ADMIN }
    public enum Status { ACTIVE, INACTIVE }
}
```

```java
// src/main/java/com/enjoy/api/domain/trip/entity/Trip.java
package com.enjoy.api.domain.trip.entity;

import com.enjoy.api.domain.user.entity.User;
import com.enjoy.api.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trips", indexes = {
    @Index(name = "idx_trip_country", columnList = "country"),
    @Index(name = "idx_trip_is_public", columnList = "isPublic"),
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Trip extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private String city;

    private Double latitude;
    private Double longitude;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    private boolean isPublic = true;
    private int likes = 0;
    private int views = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dayNumber ASC")
    private List<TripDay> days = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "trip_tags", joinColumns = @JoinColumn(name = "trip_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @Builder
    public Trip(String title, String description, String country, String city,
                Double latitude, Double longitude, LocalDate startDate, LocalDate endDate,
                boolean isPublic, User author, List<String> tags) {
        this.title = title;
        this.description = description;
        this.country = country;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isPublic = isPublic;
        this.author = author;
        if (tags != null) this.tags = tags;
    }

    public void update(String title, String description, String country, String city,
                       LocalDate startDate, LocalDate endDate, Boolean isPublic) {
        if (title != null) this.title = title;
        if (description != null) this.description = description;
        if (country != null) this.country = country;
        if (city != null) this.city = city;
        if (startDate != null) this.startDate = startDate;
        if (endDate != null) this.endDate = endDate;
        if (isPublic != null) this.isPublic = isPublic;
    }

    public void increaseViews() { this.views++; }
    public void increaseLikes() { this.likes++; }
    public void decreaseLikes() { if (this.likes > 0) this.likes--; }

    public boolean isAuthor(String userId) {
        return this.author.getId().equals(userId);
    }
}
```

### Entity 컨벤션

1. **`@NoArgsConstructor(access = PROTECTED)`** — JPA 스펙상 필요하지만 외부 직접 생성 방지
2. **`@Builder`** — 명확한 생성자에 적용. Setter 대신 Builder 사용
3. **Setter 금지** — 의미 있는 메서드로 상태 변경 (`updateProfile`, `increaseViews`)
4. **`FetchType.LAZY`** — `@ManyToOne`, `@OneToMany` 모두 LAZY 기본
5. **`cascade = CascadeType.ALL`** — 부모-자식 관계에서 생명주기 함께 관리
6. **`@Index`** — 자주 검색하는 필드에 인덱스 추가
7. **Enum은 `EnumType.STRING`** — `ORDINAL`은 순서 변경 시 데이터 깨짐

## Repository 작성 패턴

```java
// src/main/java/com/enjoy/api/domain/trip/repository/TripRepository.java
package com.enjoy.api.domain.trip.repository;

import com.enjoy.api.domain.trip.entity.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TripRepository extends JpaRepository<Trip, String> {

    Page<Trip> findByIsPublicTrue(Pageable pageable);

    Page<Trip> findByAuthorId(String authorId, Pageable pageable);

    @Query("SELECT t FROM Trip t WHERE t.isPublic = true " +
           "AND (:search IS NULL OR t.title LIKE %:search% OR t.city LIKE %:search% OR t.country LIKE %:search%) " +
           "AND (:country IS NULL OR t.country = :country)")
    Page<Trip> search(@Param("search") String search,
                      @Param("country") String country,
                      Pageable pageable);

    @Query("SELECT t FROM Trip t JOIN FETCH t.author WHERE t.id = :id")
    java.util.Optional<Trip> findByIdWithAuthor(@Param("id") String id);
}
```

### Repository 컨벤션

1. **Spring Data JPA 메서드 쿼리** — 단순 조건은 메서드명으로 (`findByIsPublicTrue`)
2. **`@Query` JPQL** — 복잡한 조건이나 JOIN FETCH 필요 시
3. **`Page<T>`** — 페이지네이션은 Spring Data의 `Pageable` 활용
4. **`JOIN FETCH`** — N+1 문제 방지를 위해 연관 엔티티 함께 조회

## DTO 작성 패턴

Request/Response를 분리한다. Java Record를 활용하면 간결하다.

```java
// src/main/java/com/enjoy/api/domain/trip/dto/TripCreateRequest.java
package com.enjoy.api.domain.trip.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record TripCreateRequest(
    @NotBlank(message = "제목은 필수입니다")
    @Size(min = 2, max = 100, message = "제목은 2~100자여야 합니다")
    String title,

    @NotBlank(message = "설명은 필수입니다")
    @Size(max = 2000)
    String description,

    @NotBlank String country,
    @NotBlank String city,

    Double latitude,
    Double longitude,

    @NotNull(message = "출발일은 필수입니다")
    LocalDate startDate,

    @NotNull(message = "도착일은 필수입니다")
    LocalDate endDate,

    List<String> tags,
    Boolean isPublic
) {}
```

```java
// src/main/java/com/enjoy/api/domain/trip/dto/TripResponse.java
package com.enjoy.api.domain.trip.dto;

import com.enjoy.api.domain.trip.entity.Trip;
import java.time.LocalDate;
import java.util.List;

public record TripResponse(
    String id,
    String title,
    String description,
    String country,
    String city,
    Double latitude,
    Double longitude,
    LocalDate startDate,
    LocalDate endDate,
    List<String> tags,
    boolean isPublic,
    int likes,
    int views,
    AuthorInfo author,
    int dayCount
) {
    public record AuthorInfo(String id, String name, String avatar) {}

    public static TripResponse from(Trip trip) {
        return new TripResponse(
            trip.getId(),
            trip.getTitle(),
            trip.getDescription(),
            trip.getCountry(),
            trip.getCity(),
            trip.getLatitude(),
            trip.getLongitude(),
            trip.getStartDate(),
            trip.getEndDate(),
            trip.getTags(),
            trip.isPublic(),
            trip.getLikes(),
            trip.getViews(),
            new AuthorInfo(
                trip.getAuthor().getId(),
                trip.getAuthor().getName(),
                trip.getAuthor().getAvatar()
            ),
            trip.getDays().size()
        );
    }
}
```

### DTO 컨벤션

1. **Java Record** 사용 — 불변 객체, 간결한 코드
2. **Request** — `XxxCreateRequest`, `XxxUpdateRequest` 네이밍
3. **Response** — `XxxResponse`. `static from(Entity)` 팩토리 메서드로 Entity→DTO 변환
4. **Bean Validation** — `@NotBlank`, `@Size`, `@NotNull` 등으로 검증
5. **Update Request** — 모든 필드 nullable. null인 필드는 수정하지 않음

## Controller 작성 패턴

```java
// src/main/java/com/enjoy/api/domain/trip/controller/TripController.java
package com.enjoy.api.domain.trip.controller;

import com.enjoy.api.domain.trip.dto.*;
import com.enjoy.api.domain.trip.service.TripService;
import com.enjoy.api.global.annotation.CurrentUser;
import com.enjoy.api.global.common.ApiResponse;
import com.enjoy.api.global.common.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Trip", description = "여행 일정 API")
@RestController
@RequestMapping("/api/v1/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "여행 일정 생성")
    public ApiResponse<TripResponse> create(
            @Valid @RequestBody TripCreateRequest request,
            @CurrentUser String userId) {
        return ApiResponse.success(tripService.create(request, userId));
    }

    @GetMapping
    @Operation(summary = "공개 여행 목록 조회")
    public ApiResponse<PageResponse<TripSummaryResponse>> findAll(
            @ModelAttribute TripSearchCondition condition,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ApiResponse.success(tripService.findAll(condition, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "여행 상세 조회")
    public ApiResponse<TripResponse> findOne(@PathVariable String id) {
        return ApiResponse.success(tripService.findOne(id));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "여행 수정")
    public ApiResponse<TripResponse> update(
            @PathVariable String id,
            @Valid @RequestBody TripUpdateRequest request,
            @CurrentUser String userId) {
        return ApiResponse.success(tripService.update(id, request, userId));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "여행 삭제")
    public ApiResponse<Void> delete(
            @PathVariable String id,
            @CurrentUser String userId) {
        tripService.delete(id, userId);
        return ApiResponse.success(null);
    }
}
```

## Service 작성 패턴

```java
// src/main/java/com/enjoy/api/domain/trip/service/TripService.java
package com.enjoy.api.domain.trip.service;

import com.enjoy.api.domain.trip.dto.*;
import com.enjoy.api.domain.trip.entity.Trip;
import com.enjoy.api.domain.trip.repository.TripRepository;
import com.enjoy.api.domain.user.entity.User;
import com.enjoy.api.domain.user.repository.UserRepository;
import com.enjoy.api.global.common.PageResponse;
import com.enjoy.api.global.exception.BusinessException;
import com.enjoy.api.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    @Transactional
    public TripResponse create(TripCreateRequest request, String userId) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Trip trip = Trip.builder()
                .title(request.title())
                .description(request.description())
                .country(request.country())
                .city(request.city())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .isPublic(request.isPublic() != null ? request.isPublic() : true)
                .author(author)
                .tags(request.tags())
                .build();

        return TripResponse.from(tripRepository.save(trip));
    }

    public PageResponse<TripSummaryResponse> findAll(TripSearchCondition condition, Pageable pageable) {
        Page<Trip> page = tripRepository.search(
                condition.search(), condition.country(), pageable);
        return PageResponse.from(page.map(TripSummaryResponse::from));
    }

    public TripResponse findOne(String id) {
        Trip trip = tripRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));
        trip.increaseViews();
        return TripResponse.from(trip);
    }

    @Transactional
    public TripResponse update(String id, TripUpdateRequest request, String userId) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));

        if (!trip.isAuthor(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        trip.update(request.title(), request.description(), request.country(),
                    request.city(), request.startDate(), request.endDate(), request.isPublic());
        return TripResponse.from(trip);
    }

    @Transactional
    public void delete(String id, String userId) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));

        if (!trip.isAuthor(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        tripRepository.delete(trip);
    }
}
```

### Service 컨벤션

1. **클래스 레벨 `@Transactional(readOnly = true)`** — 조회 성능 최적화
2. **변경 메서드에만 `@Transactional`** — create, update, delete
3. **Entity의 메서드로 상태 변경** — Service에서 Setter 직접 호출 금지
4. **DTO 변환은 DTO의 `from()` 메서드** — Service가 DTO 변환 로직을 알 필요 없음

## 공통 응답 래퍼

```java
// src/main/java/com/enjoy/api/global/common/ApiResponse.java
package com.enjoy.api.global.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private final boolean success;
    private final T data;
    private final String message;

    private ApiResponse(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, null, message);
    }
}
```

```java
// src/main/java/com/enjoy/api/global/common/PageResponse.java
package com.enjoy.api.global.common;

import org.springframework.data.domain.Page;
import java.util.List;

public record PageResponse<T>(
    List<T> content,
    int page,
    int size,
    long totalElements,
    int totalPages,
    boolean last
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
            page.getContent(),
            page.getNumber() + 1,
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.isLast()
        );
    }
}
```

## 에러 처리

```java
// src/main/java/com/enjoy/api/global/exception/ErrorCode.java
package com.enjoy.api.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // Auth
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다."),
    EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "만료된 토큰입니다."),

    // User
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 존재하는 이메일입니다."),

    // Trip
    TRIP_NOT_FOUND(HttpStatus.NOT_FOUND, "여행을 찾을 수 없습니다."),

    // Common
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 입력값입니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;
}
```

```java
// src/main/java/com/enjoy/api/global/exception/BusinessException.java
package com.enjoy.api.global.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
```

```java
// src/main/java/com/enjoy/api/global/exception/GlobalExceptionHandler.java
package com.enjoy.api.global.exception;

import com.enjoy.api.global.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException e) {
        return ResponseEntity
                .status(e.getErrorCode().getStatus())
                .body(ApiResponse.error(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .reduce((a, b) -> a + ", " + b)
                .orElse("잘못된 입력값입니다.");
        return ResponseEntity.badRequest().body(ApiResponse.error(message));
    }
}
```

## application.yml

```yaml
# src/main/resources/application.yml
spring:
  datasource:
    url: ${DATABASE_URL:jdbc:postgresql://localhost:5432/enjoy}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:postgres}
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: validate  # 프로덕션: validate, 개발: update
    open-in-view: false    # OSIV 비활성화 (성능)
    properties:
      hibernate:
        format_sql: true
        default_batch_fetch_size: 100  # N+1 방지 기본 배치

  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

server:
  port: ${PORT:8080}

jwt:
  access-secret: ${JWT_ACCESS_SECRET:dev-access-secret}
  refresh-secret: ${JWT_REFRESH_SECRET:dev-refresh-secret}
  access-expiration: 900000      # 15분
  refresh-expiration: 604800000  # 7일

springdoc:
  swagger-ui:
    path: /api/docs
  api-docs:
    path: /api/v3/api-docs
```

## Docker 구성

### Dockerfile (multi-stage)

```dockerfile
# Stage 1: Build
FROM gradle:8-jdk17-alpine AS builder
WORKDIR /app
COPY build.gradle.kts settings.gradle.kts ./
COPY gradle ./gradle
RUN gradle dependencies --no-daemon || true
COPY src ./src
RUN gradle bootJar --no-daemon

# Stage 2: Production
FROM eclipse-temurin:17-jre-alpine AS runner
WORKDIR /app
RUN addgroup --system --gid 1001 spring && adduser --system --uid 1001 spring
COPY --from=builder --chown=spring:spring /app/build/libs/*.jar app.jar
USER spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### docker-compose.yml

```yaml
services:
  api:
    build:
      context: .
      dockerfile: Dockerfile
    ports:
      - "8080:8080"
    environment:
      - DATABASE_URL=jdbc:postgresql://db:5432/enjoy
      - DB_USERNAME=postgres
      - DB_PASSWORD=postgres
      - JWT_ACCESS_SECRET=your-access-secret
      - JWT_REFRESH_SECRET=your-refresh-secret
      - SPRING_PROFILES_ACTIVE=prod
    depends_on:
      db:
        condition: service_healthy
    restart: unless-stopped

  db:
    image: postgres:16-alpine
    ports:
      - "5432:5432"
    environment:
      - POSTGRES_USER=postgres
      - POSTGRES_PASSWORD=postgres
      - POSTGRES_DB=enjoy
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 5s
      timeout: 5s
      retries: 5

volumes:
  postgres_data:
```

## 새 도메인 모듈 추가 시 체크리스트

1. `domain/<name>/entity/` — Entity 클래스 (BaseEntity 상속)
2. `domain/<name>/repository/` — JpaRepository 인터페이스
3. `domain/<name>/service/` — Service 클래스 (`@Transactional`)
4. `domain/<name>/controller/` — Controller 클래스 (`@RestController`)
5. `domain/<name>/dto/` — Request/Response Record 클래스
6. Swagger 확인: `http://localhost:8080/api/docs`

## 새 엔드포인트 추가 시 체크리스트

1. Request DTO 작성 (Bean Validation 포함)
2. Response DTO 작성 (`static from(Entity)` 메서드)
3. Repository에 쿼리 메서드 추가
4. Service 메서드 작성 (트랜잭션 관리)
5. Controller 메서드 작성 (`@Operation`, HTTP 메서드, 인증)
6. 에러 케이스 확인 (ErrorCode 추가 필요 시)

## API 경로 컨벤션

```
GET    /api/v1/trips          → 목록 조회 (Pageable, 검색/필터)
GET    /api/v1/trips/{id}     → 단건 조회
POST   /api/v1/trips          → 생성 (인증 필요)
PUT    /api/v1/trips/{id}     → 수정 (인증 + 소유자 확인)
DELETE /api/v1/trips/{id}     → 삭제 (인증 + 소유자 확인)

POST   /api/v1/auth/register  → 회원가입
POST   /api/v1/auth/login     → 로그인
POST   /api/v1/auth/refresh   → 토큰 갱신
```

- 리소스명은 복수형 소문자 (`trips`, `users`)
- Path Variable은 `{id}` (중괄호)
- 버전 prefix: `/api/v1/`
