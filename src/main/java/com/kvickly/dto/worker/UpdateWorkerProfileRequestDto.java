package com.kvickly.dto.worker;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateWorkerProfileRequestDto(
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number format")
        String alternateMobileNumber,

        @Email(message = "Invalid email address format")
        @Size(max = 254, message = "Email cannot exceed 254 characters")
        String emailId,

        @Size(max = 500, message = "Bio cannot exceed 500 characters")
        @Pattern(regexp = "^[\\p{L}\\p{N}\\p{P}\\p{Z}\\n]*$", message = "Bio can only contain letters, numbers, punctuation, and spaces")
        String bio
) {
}
