package com.kvickly.dto.worker;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateWorkerProfileRequestDto(
        @Pattern(regexp = "^[6-9]\\d{9}$")
        String alternateMobileNumber,

        @Email
        @Size(max = 254)
        String emailId,

        @Size(max = 500)
        String bio
) {
}
