package com.enjoy.api.domain.user.dto;

import com.enjoy.api.domain.user.entity.User;

public record UserResponse(
        String id,
        String name,
        String email,
        String avatar,
        String bio,
        String role,
        String createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAvatar(),
                user.getBio(),
                user.getRole().name(),
                user.getCreatedAt().toString()
        );
    }
}
