package com.kvickly.interfaces.worker;

import java.time.Instant;
import java.util.UUID;

public interface DigiLockerClient {

    String providerName();

    DigiLockerSession createRequest();

    DigiLockerStatus getStatus(UUID requestId);

    DigiLockerAadhaarData fetchAadhaar(UUID requestId);

    void revoke(UUID requestId);

    record DigiLockerSession(
            UUID id,
            String status,
            String url,
            Instant validUpto
    ) {}

    record DigiLockerStatus(
            UUID id,
            String status,
            Instant validUpto
    ) {}

    record DigiLockerAadhaarData(
            String name,
            String dateOfBirth,
            String gender,
            String maskedNumber,
            boolean signatureVerified
    ) {}
}
