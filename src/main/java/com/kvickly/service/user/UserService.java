package com.kvickly.service.user;

import com.kvickly.dto.user.MeResponseDto;
import com.kvickly.entity.user.Status;
import com.kvickly.entity.user.User;
import com.kvickly.exception.ApiException;
import com.kvickly.interfaces.user.UserServiceIntf;
import com.kvickly.mapper.user.UserMapper;
import com.kvickly.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class UserService implements UserServiceIntf {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public MeResponseDto getMe(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

        if (user.getStatus() == Status.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "Account is suspended");
        }

        return userMapper.toMeResponse(user);
    }

    @Override
    @Transactional
    public MeResponseDto updateName(UUID userId, String name) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

        if (user.getStatus() == Status.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "Account is suspended");
        }

        user.setName(name);
        User saved = userRepository.save(user);
        return userMapper.toMeResponse(saved);
    }
}
