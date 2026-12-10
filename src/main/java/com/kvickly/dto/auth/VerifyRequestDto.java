package com.kvickly.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VerifyRequestDto(
        @NotBlank(message = "Phone number is required")
        @Size(min = 10, max = 10, message = "Phone number must be exactly 10 digits")
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number format")
        String phone,

        @NotBlank(message = "OTP code is required")
        @Size(min = 6, max = 6, message = "OTP must be 6 digits")
        @Pattern(regexp = "^\\d{6}$", message = "OTP must contain only digits")
        String code,

        @Size(max = 128, message = "Device ID cannot exceed 128 characters")
        @Pattern(regexp = "^[a-zA-Z0-9_\\-:]*$", message = "Device ID contains invalid characters")
        String deviceId,

        @Pattern(regexp = "^(CUSTOMER|WORKER|customer|worker)?$", message = "Role must be either CUSTOMER or WORKER")
        String role
) {}
