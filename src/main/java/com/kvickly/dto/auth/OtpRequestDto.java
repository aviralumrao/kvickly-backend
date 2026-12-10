package com.kvickly.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OtpRequestDto(
        @NotBlank(message = "Phone number is required")
        @Size(min = 10, max = 10, message = "Phone number must be exactly 10 digits")
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number format")
        String phone
) {}
