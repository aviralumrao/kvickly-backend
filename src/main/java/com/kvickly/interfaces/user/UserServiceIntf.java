package com.kvickly.interfaces.user;

import com.kvickly.dto.user.MeResponseDto;

import java.util.UUID;

public interface UserServiceIntf {
    MeResponseDto getMe(UUID userId);
}
