package com.kvickly.service.worker;

import com.kvickly.interfaces.worker.DigiLockerClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.kyc.provider", havingValue = "stub", matchIfMissing = true)
class StubDigiLockerClient implements DigiLockerClient {

    private static final String PROVIDER = "STUB_DIGILOCKER";
    private static final long SESSION_TTL_MINUTES = 15;

    @Override
    public String providerName() {
        return PROVIDER;
    }

    @Override
    public DigiLockerSession createRequest() {
        UUID id = UUID.randomUUID();
        Instant validUpto = Instant.now().plus(SESSION_TTL_MINUTES, ChronoUnit.MINUTES);
        log.info("Stub DigiLocker createRequest {}", id);
        return new DigiLockerSession(
                id,
                "unauthenticated",
                "https://stub.digilocker.local/consent/" + id,
                validUpto
        );
    }

    @Override
    public DigiLockerStatus getStatus(UUID requestId) {
        Instant validUpto = Instant.now().plus(SESSION_TTL_MINUTES, ChronoUnit.MINUTES);
        log.info("Stub DigiLocker getStatus {}", requestId);
        return new DigiLockerStatus(requestId, "authenticated", validUpto);
    }

    @Override
    public DigiLockerAadhaarData fetchAadhaar(UUID requestId) {
        log.info("Stub DigiLocker fetchAadhaar {}", requestId);
        return new DigiLockerAadhaarData(
                "Stub Worker",
                "01-01-1995",
                "M",
                "xxxx-xxxx-1234",
                true
        );
    }

    @Override
    public void revoke(UUID requestId) {
        log.info("Stub DigiLocker revoke {}", requestId);
    }
}
