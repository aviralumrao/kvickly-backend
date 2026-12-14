package com.kvickly.dto.worker;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateWorkerProfileRequestDto(
        @NotBlank
        @Size(max = 128)
        @Pattern(regexp = "^[\\p{L}\\p{M}]+(?:[ '\\u2019-][\\p{L}\\p{M}]+)*$")
        String name,

        @NotBlank
        @Pattern(regexp = "^(MALE|FEMALE|OTHERS)$")
        String gender,

        @NotNull
        @Past
        LocalDate dateOfBirth,

        @NotBlank
        @Size(max = 2048)
        @Pattern(regexp = "^https://\\S+$")
        String profilePictureUrl,

        @Pattern(regexp = "^[6-9]\\d{9}$")
        String alternateMobileNumber,

        @Email
        @Size(max = 254)
        String emailId,

        @Size(max = 500)
        String bio,

        @NotBlank
        @Size(max = 200)
        String address,

        @NotBlank
        @Pattern(regexp = "^[1-9]\\d{5}$")
        String pincode,

        @NotBlank
        @Size(max = 100)
        @Pattern(regexp = "^[\\p{L}\\p{M}]+(?:[ '\\u2019-][\\p{L}\\p{M}]+)*$")
        String state,

        @NotBlank
        @Size(max = 100)
        @Pattern(regexp = "^[\\p{L}\\p{M}]+(?:[ '\\u2019-][\\p{L}\\p{M}]+)*$")
        String city
) {
}
