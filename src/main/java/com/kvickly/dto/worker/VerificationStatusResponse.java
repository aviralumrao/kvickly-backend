package com.kvickly.dto.worker;

import java.time.Instant;
import java.util.UUID;

public record VerificationStatusResponse(
        UUID verificationId,
        String provider,
        String status,
        String consentedScopes,
        String maskedAadhaar,
        String rejectionReason,
        Instant validUpto,
        Instant completedAt,
        Instant createdAt
) {
}
