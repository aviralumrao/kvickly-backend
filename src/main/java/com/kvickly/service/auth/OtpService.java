package com.kvickly.service.auth;

import com.kvickly.config.AppConfigProperties;
import com.kvickly.dto.auth.OtpSendResult;
import com.kvickly.exception.ApiException;
import com.kvickly.interfaces.auth.OtpServiceIntf;
import com.kvickly.interfaces.auth.SmsSender;
import com.kvickly.util.Crypto;
import com.kvickly.util.Phones;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OtpService implements OtpServiceIntf {

    private final StringRedisTemplate redis;
    private final SmsSender smsSender;
    private final AppConfigProperties props;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    @Override
    public OtpSendResult send(String rawPhone) {
        String phone = Phones.norm(rawPhone);

        String codeKey = "otp:code:" + phone;
        String cooldownKey = "otp:cooldown:" + phone;
        Duration ttl = Duration.ofMinutes(props.otp().ttlMinutes());
        Duration cooldown = Duration.ofSeconds(props.otp().cooldownSeconds());

        if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(cooldownKey, "1", cooldown))) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "OTP_RESEND_COOLDOWN", "Please wait before requesting another OTP");
        }

        if (count("otp:hourly:" + phone, Duration.ofHours(1)) > props.otp().maxHourly()
                || count("otp:daily:" + phone, Duration.ofDays(1)) > props.otp().maxDaily()) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "OTP_RATE_LIMITED", "Too many OTP requests, try again later");
        }

        String code = String.format("%06d", random.nextInt(1_000_000));
        Instant now = clock.instant();

        redis.opsForValue().set(codeKey, hash(phone, code), ttl);
        redis.delete("otp:attempts:" + phone);

        try {
            smsSender.sendSms(phone, "Your Kvickly verification code is: " + code);
        } catch (RuntimeException e) {
            redis.delete(List.of(codeKey, cooldownKey));
            throw e;
        }

        return new OtpSendResult(now, now.plus(ttl), now.plus(cooldown));
    }

    @Override
    public void verify(String rawPhone, String code) {
        String phone = Phones.norm(rawPhone);
        String codeKey = "otp:code:" + phone;
        String attemptsKey = "otp:attempts:" + phone;

        String stored = redis.opsForValue().get(codeKey);
        if (stored == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "OTP_EXPIRED", "OTP expired or not requested");
        }

        if (count(attemptsKey, Duration.ofMinutes(props.otp().ttlMinutes())) > props.otp().maxAttempts()) {
            redis.delete(List.of(codeKey, attemptsKey));
            throw new ApiException(HttpStatus.UNAUTHORIZED, "OTP_EXPIRED", "Too many attempts, request a new OTP");
        }

        if (!MessageDigest.isEqual(stored.getBytes(StandardCharsets.UTF_8), hash(phone, code).getBytes(StandardCharsets.UTF_8))) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "OTP_INVALID", "Incorrect OTP");
        }

        redis.delete(List.of(codeKey, attemptsKey));
    }

    private long count(String key, Duration ttl) {
        Long n = redis.opsForValue().increment(key);
        if (n == null) {
            throw new IllegalStateException("Redis increment returned null");
        }
        if (n == 1) {
            redis.expire(key, ttl);
        }
        return n;
    }

    private String hash(String phone, String code) {
        return Crypto.hmacSha256(phone + ":" + code, props.otp().hmacKey());
    }
}