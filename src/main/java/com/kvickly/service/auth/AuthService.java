package com.kvickly.service.auth;

import com.kvickly.config.AppConfigProperties;
import com.kvickly.dto.auth.AuthResponseDto;
import com.kvickly.entity.auth.RefreshToken;
import com.kvickly.entity.user.Role;
import com.kvickly.entity.user.Status;
import com.kvickly.entity.user.User;
import com.kvickly.exception.ApiException;
import com.kvickly.interfaces.auth.AuthServiceIntf;
import com.kvickly.interfaces.auth.OtpServiceIntf;
import com.kvickly.interfaces.auth.TokenServiceIntf;
import com.kvickly.repository.auth.RefreshTokenRepository;
import com.kvickly.repository.user.UserRepository;
import com.kvickly.util.Crypto;
import com.kvickly.util.Phones;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AuthService implements AuthServiceIntf {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final OtpServiceIntf otpService;
    private final TokenServiceIntf tokenService;
    private final AppConfigProperties props;

    @Override
    @Transactional
    public AuthResponseDto verifyAndLogin(String rawPhone, String code, String deviceId, String requestedRole) {
        String phone = Phones.norm(rawPhone);

        otpService.verify(rawPhone, code);

        Role targetRole = Role.CUSTOMER;
        if (requestedRole != null && !requestedRole.isBlank()) {
            targetRole = Role.valueOf(requestedRole.toUpperCase());
        }
        final Role finalTargetRole = targetRole;

        User user = userRepository.findByPhone(phone).orElseGet(() -> {
            User newUser = new User();
            newUser.setPhone(phone);
            newUser.setRole(finalTargetRole);
            newUser.setStatus(Status.ACTIVE);
            return userRepository.save(newUser);
        });

        if (requestedRole != null && !requestedRole.isBlank()) {
            Role parsedRole = Role.valueOf(requestedRole.toUpperCase());
            if (user.getRole() != parsedRole) {
                user.setRole(parsedRole);
                user = userRepository.save(user);
            }
        }

        if (user.getStatus() == Status.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "Account is suspended");
        }

        String device = (deviceId != null && !deviceId.isBlank()) ? deviceId : "default-device";
        refreshTokenRepository.revokeDevice(user.getId(), device);

        UUID familyId = UUID.randomUUID();
        String rawRefreshToken = tokenService.generateRefreshToken();
        String tokenHash = Crypto.sha256(rawRefreshToken);
        Instant now = Instant.now();
        Instant familyExpiresAt = now.plus(Duration.ofDays(props.jwt().sessionExpirationDays()));
        Instant expiresAt = now.plus(Duration.ofDays(props.jwt().refreshExpirationDays()));

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setFamilyId(familyId);
        refreshToken.setDeviceId(device);
        refreshToken.setExpiresAt(expiresAt);
        refreshToken.setRevoked(false);
        refreshToken.setFamilyExpiresAt(familyExpiresAt);
        refreshTokenRepository.save(refreshToken);

        String accessToken = tokenService.generateAccessToken(user);

        return AuthResponseDto.from(
                accessToken,
                rawRefreshToken,
                now,
                expiresAt,
                familyExpiresAt,
                props.jwt().expirationMs() / 1000,
                user
        );
    }

    @Override
    @Transactional
    public AuthResponseDto refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_INVALID", "Refresh token is invalid");
        }

        Instant now = Instant.now();
        RefreshToken token = refreshTokenRepository.lockByHash(Crypto.sha256(rawRefreshToken))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_INVALID", "Refresh token is invalid"));

        if (token.isRevoked()) {
            if (isReplayWithinGrace(token, now)) {
                return reissue(token, now);
            }
            log.warn("Refresh token reuse detected for family {}", token.getFamilyId());
            refreshTokenRepository.revokeFamily(token.getFamilyId());
            throw new ApiException(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_REUSED", "Refresh token has been reused");
        }

        if (!now.isBefore(token.getExpiresAt()) || !now.isBefore(token.getFamilyExpiresAt())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_EXPIRED", "Refresh token has expired");
        }

        User user = token.getUser();
        if (user.getStatus() == Status.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "Account is suspended");
        }

        String rawNewToken = tokenService.generateRefreshToken();
        String newHash = Crypto.sha256(rawNewToken);
        if (refreshTokenRepository.rotate(token.getId(), newHash, now) == 0) {
            throw new ApiException(HttpStatus.CONFLICT, "REFRESH_TOKEN_CONFLICT", "Refresh token was already rotated");
        }

        RefreshToken next = new RefreshToken();
        next.setUser(user);
        next.setTokenHash(newHash);
        next.setFamilyId(token.getFamilyId());
        next.setDeviceId(token.getDeviceId());
        next.setFamilyExpiresAt(token.getFamilyExpiresAt());
        next.setExpiresAt(nextExpiry(now, token.getFamilyExpiresAt()));
        next.setRevoked(false);
        refreshTokenRepository.save(next);

        return AuthResponseDto.from(
                tokenService.generateAccessToken(user),
                rawNewToken,
                now,
                next.getExpiresAt(),
                token.getFamilyExpiresAt(),
                props.jwt().expirationMs() / 1000,
                user
        );
    }

    private boolean isReplayWithinGrace(RefreshToken token, Instant now) {
        return token.getRotatedAt() != null
                && token.getReplacedByHash() != null
                && now.isBefore(token.getRotatedAt().plusSeconds(props.jwt().replayGraceSeconds()));
    }

    private AuthResponseDto reissue(RefreshToken token, Instant now) {
        RefreshToken successor = refreshTokenRepository.findByTokenHash(token.getReplacedByHash())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_INVALID", "Refresh token is invalid"));
        if (successor.isRevoked()
                || !now.isBefore(successor.getExpiresAt())
                || !now.isBefore(successor.getFamilyExpiresAt())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_INVALID", "Refresh token is invalid");
        }
        User user = token.getUser();
        if (user.getStatus() == Status.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "Account is suspended");
        }

        String rawNewToken = tokenService.generateRefreshToken();
        String newHash = Crypto.sha256(rawNewToken);
        if (refreshTokenRepository.rotate(successor.getId(), newHash, now) == 0) {
            throw new ApiException(HttpStatus.CONFLICT, "REFRESH_TOKEN_CONFLICT", "Refresh token was already rotated");
        }
        refreshTokenRepository.updateReplacedByHash(token.getId(), newHash);

        RefreshToken next = new RefreshToken();
        next.setUser(user);
        next.setTokenHash(newHash);
        next.setFamilyId(token.getFamilyId());
        next.setDeviceId(token.getDeviceId());
        next.setFamilyExpiresAt(token.getFamilyExpiresAt());
        next.setExpiresAt(nextExpiry(now, token.getFamilyExpiresAt()));
        next.setRevoked(false);
        refreshTokenRepository.save(next);

        return AuthResponseDto.from(
                tokenService.generateAccessToken(user),
                rawNewToken,
                now,
                next.getExpiresAt(),
                token.getFamilyExpiresAt(),
                props.jwt().expirationMs() / 1000,
                user
        );
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.revokeByHash(Crypto.sha256(rawRefreshToken));
    }

    @Override
    @Transactional
    public void logoutAll(UUID userId) {
        refreshTokenRepository.revokeUser(userId);
    }

    private Instant nextExpiry(Instant now, Instant familyExpiresAt) {
        Instant expiry = now.plus(Duration.ofDays(props.jwt().refreshExpirationDays()));
        return expiry.isBefore(familyExpiresAt) ? expiry : familyExpiresAt;
    }
}