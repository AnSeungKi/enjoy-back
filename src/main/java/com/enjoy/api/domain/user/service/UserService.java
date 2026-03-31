package com.enjoy.api.domain.user.service;

import com.enjoy.api.domain.user.dto.UserResponse;
import com.enjoy.api.domain.user.entity.User;
import com.enjoy.api.domain.user.repository.UserRepository;
import com.enjoy.api.global.exception.BusinessException;
import com.enjoy.api.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserResponse findById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateProfile(String userId, String name, String bio, String avatar) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        user.updateProfile(name, bio, avatar);
        return UserResponse.from(user);
    }
}
