package com.enjoy.api.domain.trip.controller;

import com.enjoy.api.domain.trip.dto.*;
import com.enjoy.api.domain.trip.service.TripService;
import com.enjoy.api.global.annotation.CurrentUser;
import com.enjoy.api.global.common.ApiResponse;
import com.enjoy.api.global.common.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    public ApiResponse<PageResponse<TripResponse>> findAll(
            @ModelAttribute TripSearchCondition condition,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.success(tripService.findAll(condition, pageable));
    }

    @GetMapping("/my")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "내 여행 목록 조회")
    public ApiResponse<PageResponse<TripResponse>> findMyTrips(
            @CurrentUser String userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.success(tripService.findMyTrips(userId, pageable));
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
    public ApiResponse<Void> delete(@PathVariable String id, @CurrentUser String userId) {
        tripService.delete(id, userId);
        return ApiResponse.success(null);
    }

    @PostMapping("/{id}/like")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "좋아요 토글")
    public ApiResponse<Void> toggleLike(@PathVariable String id, @CurrentUser String userId) {
        tripService.toggleLike(id, userId);
        return ApiResponse.success(null);
    }
}
