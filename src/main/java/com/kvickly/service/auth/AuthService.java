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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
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

        otpService.verify(phone, code);

        User user = userRepository.findByPhone(phone).orElseGet(() -> {
            Role role = Role.CUSTOMER;
            Status status = Status.ACTIVE;

            if (requestedRole != null) {
                try {
                    Role parsedRole = Role.valueOf(requestedRole.toUpperCase());
                    if (parsedRole == Role.WORKER) {
                        role = Role.WORKER;
                        status = Status.PENDING_VERIFICATION;
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }

            User newUser = new User();
            newUser.setPhone(phone);
            newUser.setRole(role);
            newUser.setStatus(status);
            return userRepository.save(newUser);
        });

        if (user.getStatus() == Status.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "Account is suspended");
        }

        String device = (deviceId != null && !deviceId.isBlank()) ? deviceId : "default-device";
        refreshTokenRepository.revokeDevice(user.getId(), device);

        UUID familyId = UUID.randomUUID();
        String rawRefreshToken = tokenService.generateRefreshToken();
        String tokenHash = Crypto.sha256(rawRefreshToken);
        Instant now = Instant.now();
        Instant expiresAt = now.plus(Duration.ofDays(props.jwt().refreshExpirationDays()));

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setFamilyId(familyId);
        refreshToken.setDeviceId(device);
        refreshToken.setExpiresAt(expiresAt);
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);

        String accessToken = tokenService.generateAccessToken(user);

        return AuthResponseDto.from(
                accessToken,
                rawRefreshToken,
                now,
                expiresAt,
                now.plus(Duration.ofDays(props.jwt().sessionExpirationDays())),
                props.jwt().expirationMs() / 1_000,
                user
        );
    }
}
