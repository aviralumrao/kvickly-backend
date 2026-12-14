package com.kvickly.dto.worker;

import java.time.LocalDate;

public record WorkerProfileResponseDto(
        String name,
        String gender,
        LocalDate dateOfBirth,
        String profilePictureUrl,
        String alternateMobileNumber,
        String emailId,
        String bio,
        String address,
        String pincode,
        String state,
        String city
) {
}
