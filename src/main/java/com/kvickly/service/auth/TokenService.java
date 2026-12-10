package com.kvickly.service.auth;

import com.kvickly.config.AppConfigProperties;
import com.kvickly.entity.user.User;
import com.kvickly.interfaces.auth.TokenServiceIntf;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class TokenService implements TokenServiceIntf {

    private final JwtEncoder jwtEncoder;
    private final AppConfigProperties props;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateAccessToken(User user) {
        Instant now = clock.instant();
        Instant expiry = now.plusMillis(props.jwt().expirationMs());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("kvickly")
                .issuedAt(now)
                .expiresAt(expiry)
                .subject(user.getId().toString())
                .claim("role", user.getRole().name())
                .build();

        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }

    @Override
    public String generateRefreshToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}
