package com.kvickly.interfaces.worker;

import com.kvickly.dto.worker.CompleteVerificationRequest;
import com.kvickly.dto.worker.InitiateVerificationResponse;
import com.kvickly.dto.worker.VerificationStatusResponse;

import java.util.UUID;

public interface WorkerVerificationServiceIntf {

    InitiateVerificationResponse initiateDigiLocker(UUID workerId);

    VerificationStatusResponse completeVerification(
            UUID workerId,
            UUID verificationId,
            CompleteVerificationRequest request
    );

    VerificationStatusResponse getLatestVerification(UUID workerId);
}
