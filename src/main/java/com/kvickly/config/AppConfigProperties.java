package com.kvickly.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record AppConfigProperties(
        Jwt jwt,
        Otp otp,
        Cookie cookie,
        Sms sms
) {
    public record Jwt(
            @NotBlank String secret,
            long expirationMs,
            int refreshExpirationDays,
            int sessionExpirationDays,
            long replayGraceSeconds
    ) {}

    public record Otp(
            @NotBlank String hmacKey,
            long ttlMinutes,
            long cooldownSeconds,
            long maxAttempts,
            long maxHourly,
            long maxDaily,
            long maxGlobalDaily
    ) {}

    public record Cookie(
            boolean refreshSecure
    ) {}

    public record Sms(
            String provider,
            String apiKey,
            String webhookSecret,
            String baseUrl,
            long timeoutSeconds,
            long maxDaily
    ) {}
}