package com.kvickly.dto.user;

import com.kvickly.entity.user.Role;
import com.kvickly.entity.user.Status;

public record MeResponseDto(
        String phone,
        String name,
        Role role,
        Status status
) {
}
