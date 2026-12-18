package com.kvickly.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateNameRequestDto(
        @NotBlank
        @Pattern(regexp = "/^[a-zA-Z]+([ '-][a-zA-Z]+)*$/", message = "Name must contain only letters")
        String name
) {
}