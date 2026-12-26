package com.kvickly.mapper.worker;

import com.kvickly.dto.worker.InitiateVerificationResponse;
import com.kvickly.dto.worker.VerificationStatusResponse;
import com.kvickly.entity.worker.WorkerVerification;
import org.springframework.stereotype.Component;

@Component
public class WorkerVerificationMapper {

    public InitiateVerificationResponse toInitiateResponse(WorkerVerification verification, String url) {
        return new InitiateVerificationResponse(
                verification.getId(),
                url,
                verification.getValidUpto()
        );
    }

    public VerificationStatusResponse toStatusResponse(WorkerVerification verification) {
        return new VerificationStatusResponse(
                verification.getId(),
                verification.getProvider(),
                verification.getStatus().name(),
                verification.getConsentedScopes(),
                verification.getMaskedAadhaar(),
                verification.getRejectionReason(),
                verification.getValidUpto(),
                verification.getCompletedAt(),
                verification.getCreatedAt()
        );
    }
}
