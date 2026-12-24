package com.kvickly.dto.worker;

import java.time.Instant;
import java.util.UUID;

public record InitiateVerificationResponse(
        UUID verificationId,
        String url,
        Instant validUpto
) {
}
