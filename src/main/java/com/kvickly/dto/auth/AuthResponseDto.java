package com.kvickly.dto.auth;

import com.kvickly.entity.user.Role;
import com.kvickly.entity.user.Status;
import com.kvickly.entity.user.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.Instant;

public record AuthResponseDto(
        String accessToken,
        String tokenType,
        long expiresIn,
        Instant serverTime,
        Instant refreshExpiresAt,
        Instant sessionExpiresAt,
        @JsonIgnore String refreshToken,
        UserDto user
) {
    public record UserDto(
            String phone,
            String name,
            Role role,
            Status status
    ) {}

    public static AuthResponseDto from(
            String accessToken,
            String refreshToken,
            Instant serverTime,
            Instant refreshExpiresAt,
            Instant sessionExpiresAt,
            long expiresIn,
            User user
    ) {
        return new AuthResponseDto(
                accessToken,
                "Bearer",
                expiresIn,
                serverTime,
                refreshExpiresAt,
                sessionExpiresAt,
                refreshToken,
                new UserDto(user.getPhone(), user.getName(), user.getRole(), user.getStatus())
        );
    }
}
