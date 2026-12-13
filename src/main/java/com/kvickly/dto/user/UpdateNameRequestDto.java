package com.kvickly.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateNameRequestDto(
        @NotBlank
        @Pattern(regexp = "^[\\p{L}\\p{M}]+$", message = "Name must contain only letters")
        String name
) {
}