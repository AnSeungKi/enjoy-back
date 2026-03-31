package com.enjoy.api.domain.comment.dto;

import com.enjoy.api.domain.comment.entity.TripComment;
import java.time.LocalDateTime;
import java.util.List;

public record CommentResponse(
        String id,
        String content,
        AuthorInfo author,
        LocalDateTime createdAt,
        List<CommentResponse> replies
) {
    public record AuthorInfo(String id, String name, String avatar) {}

    public static CommentResponse from(TripComment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                new AuthorInfo(
                        comment.getUser().getId(),
                        comment.getUser().getName(),
                        comment.getUser().getAvatar()
                ),
                comment.getCreatedAt(),
                comment.getReplies().stream().map(CommentResponse::from).toList()
        );
    }
}
