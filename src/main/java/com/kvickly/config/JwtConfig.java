package com.kvickly.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtConfig {

    private final AppConfigProperties props;

    public JwtConfig(AppConfigProperties props) {
        this.props = props;
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        byte[] secretBytes = props.jwt().secret().getBytes(StandardCharsets.UTF_8);
        var originalKey = new ImmutableSecret<>(secretBytes);
        return new NimbusJwtEncoder(originalKey);
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        byte[] secretBytes = props.jwt().secret().getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(secretBytes, "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}
