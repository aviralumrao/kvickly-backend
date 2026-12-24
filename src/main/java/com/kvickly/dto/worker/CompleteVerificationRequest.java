package com.kvickly.dto.worker;

import jakarta.validation.constraints.NotNull;

public record CompleteVerificationRequest(
        @NotNull Boolean success,
        String scope,
        String errCode,
        String errMessage
) {
}
