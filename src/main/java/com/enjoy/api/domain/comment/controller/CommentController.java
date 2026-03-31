package com.enjoy.api.domain.comment.controller;

import com.enjoy.api.domain.comment.dto.*;
import com.enjoy.api.domain.comment.service.CommentService;
import com.enjoy.api.global.annotation.CurrentUser;
import com.enjoy.api.global.common.ApiResponse;
import com.enjoy.api.global.common.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Comment", description = "댓글 API")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/trips/{tripId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "댓글 작성")
    public ApiResponse<CommentResponse> create(
            @PathVariable String tripId,
            @Valid @RequestBody CommentCreateRequest request,
            @CurrentUser String userId) {
        return ApiResponse.success(commentService.create(tripId, request, userId));
    }

    @GetMapping("/trips/{tripId}/comments")
    @Operation(summary = "댓글 목록 조회")
    public ApiResponse<PageResponse<CommentResponse>> findByTripId(
            @PathVariable String tripId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.success(commentService.findByTripId(tripId, pageable));
    }

    @DeleteMapping("/comments/{commentId}")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "댓글 삭제")
    public ApiResponse<Void> delete(@PathVariable String commentId, @CurrentUser String userId) {
        commentService.delete(commentId, userId);
        return ApiResponse.success(null);
    }
}
