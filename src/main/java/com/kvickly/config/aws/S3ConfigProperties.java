package com.kvickly.config.aws;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;


@ConfigurationProperties(prefix = "app.s3")
@Validated
public record S3ConfigProperties(
        @NotBlank String bucket,
        @NotBlank String region,
        @NotBlank String accessKey,
        @NotBlank String secretKey,
        @Positive int presignedUrlExpirationMinutes,
        ProfilePictures profilePictures
){
    public record ProfilePictures(
            @NotBlank String prefix,
            @Positive int maxSizeMb,
            @NotNull List<String> allowedTypes
            )
    {}
}
