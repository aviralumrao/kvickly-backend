package com.kvickly.service.auth;

import com.kvickly.entity.user.User;
import com.kvickly.repository.user.UserRepository;
import com.kvickly.repository.auth.RefreshTokenRepository;
import com.kvickly.util.Crypto;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtConfig jwtConfig;

    public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository, JwtConfig jwtConfig) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtConfig = jwtConfig;
    }

    public Optional<User> mint(String phone, String name, String role) {
        User user = findOrCreateUser(phone, name, role);
        if (user == null) {
            throw new IllegalArgumentException("User not found for phone: " + phone);
        }
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.user = user;
        refreshToken.tokenHash = Crypto.sha256(user.getPhone());
        refreshToken.familyId = generateFamily(user.id);
        refreshToken.deviceId = getUserDeviceId(user);
        refreshToken.expiresAt = Instant.now().plusDays(90);
        refreshToken.revoked = false;
        refreshToken.createdAt = Instant.now();
        refreshToken.save();
        return refreshToken;
    }

    public Optional<RefreshToken> verify(String tokenHash, UUID userId, UUID familyId, String deviceId) {
        RefreshToken existing = refreshTokenRepository.findByTokenHash(tokenHash);
        if (existing != null && !existing.revoked && existing.user.id.equals(userId) && existing.deviceId.equals(deviceId)) {
            return Optional.of(existing);
        }
        return Optional.empty();
    }

}
