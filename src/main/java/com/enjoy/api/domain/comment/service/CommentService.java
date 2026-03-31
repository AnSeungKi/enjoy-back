package com.enjoy.api.domain.comment.service;

import com.enjoy.api.domain.comment.dto.*;
import com.enjoy.api.domain.comment.entity.TripComment;
import com.enjoy.api.domain.comment.repository.TripCommentRepository;
import com.enjoy.api.domain.trip.entity.Trip;
import com.enjoy.api.domain.trip.repository.TripRepository;
import com.enjoy.api.domain.user.entity.User;
import com.enjoy.api.domain.user.repository.UserRepository;
import com.enjoy.api.global.common.PageResponse;
import com.enjoy.api.global.exception.BusinessException;
import com.enjoy.api.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final TripCommentRepository commentRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    @Transactional
    public CommentResponse create(String tripId, CommentCreateRequest request, String userId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        TripComment parent = null;
        if (request.parentId() != null) {
            parent = commentRepository.findById(request.parentId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));
        }

        TripComment comment = TripComment.builder()
                .content(request.content())
                .user(user)
                .trip(trip)
                .parent(parent)
                .build();

        return CommentResponse.from(commentRepository.save(comment));
    }

    public PageResponse<CommentResponse> findByTripId(String tripId, Pageable pageable) {
        var page = commentRepository.findByTripIdAndParentIsNull(tripId, pageable);
        return PageResponse.from(page.map(CommentResponse::from));
    }

    @Transactional
    public void delete(String commentId, String userId) {
        TripComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));

        if (!comment.isAuthor(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        commentRepository.delete(comment);
    }
}
