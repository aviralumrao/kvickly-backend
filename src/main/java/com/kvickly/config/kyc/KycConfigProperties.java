package com.kvickly.config.kyc;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.kyc")
public record KycConfigProperties(
        String provider,
        Setu setu
) {
    public record Setu(
            String baseUrl,
            String clientId,
            String clientSecret,
            String productInstanceId,
            String redirectUrl,
            long timeoutSeconds
    ) {}
}
