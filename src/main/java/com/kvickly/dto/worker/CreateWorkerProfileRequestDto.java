package com.kvickly.dto.worker;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateWorkerProfileRequestDto(
        @NotBlank(message = "Name is required")
        @Size(max = 128, message = "Name cannot exceed 128 characters")
        @Pattern(regexp = "^[\\p{L}][\\p{L}.'-]*(?:\\s+[\\p{L}][\\p{L}.'-]*)*$", message = "Name contains invalid characters")
        String name,

        @NotBlank(message = "Gender is required")
        @Pattern(regexp = "^(MALE|FEMALE|OTHERS)$", message = "Gender must be MALE, FEMALE, or OTHERS")
        String gender,

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be a past date")
        LocalDate dateOfBirth,

        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number format")
        String alternateMobileNumber,

        @Email(message = "Invalid email address format")
        @Size(max = 254, message = "Email cannot exceed 254 characters")
        String emailId,

        @Size(max = 500, message = "Bio cannot exceed 500 characters")
        @Pattern(regexp = "^[\\p{L}\\p{N}\\p{P}\\p{Z}\\n]*$", message = "Bio can only contain letters, numbers, punctuation, and spaces")
        String bio,

        @NotBlank(message = "Address is required")
        @Size(max = 200, message = "Address cannot exceed 200 characters")
        @Pattern(regexp = "^[\\p{L}\\p{N}\\p{P}\\p{Z}]*$", message = "Address can only contain letters, numbers, punctuation, and spaces")
        String address,

        @NotBlank(message = "Pincode is required")
        @Pattern(regexp = "^[1-9]\\d{5}$", message = "Invalid pincode format")
        String pincode,

        @NotBlank(message = "State is required")
        @Size(max = 100, message = "State cannot exceed 100 characters")
        @Pattern(regexp = "^[\\p{L}\\p{M}]+(?:[ '\\u2019-][\\p{L}\\p{M}]+)*$", message = "Invalid state format")
        String state,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City cannot exceed 100 characters")
        @Pattern(regexp = "^[\\p{L}\\p{M}]+(?:[ '\\u2019-][\\p{L}\\p{M}]+)*$", message = "Invalid city format")
        String city
) {
}
