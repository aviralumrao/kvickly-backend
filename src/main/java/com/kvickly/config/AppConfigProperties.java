package com.kvickly.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record AppConfigProperties(
        Jwt jwt,
        Otp otp
) {
    public record Jwt(
            @NotBlank String secret,
            long expirationMs,
            int refreshExpirationDays,
            int sessionExpirationDays
    ) {}

    public record Otp(
            @NotBlank String hmacKey,
            long ttlMinutes,
            long cooldownSeconds,
            long maxAttempts,
            long maxHourly,
            long maxDaily
    ) {}
}