package com.kvickly.service.worker;

import com.kvickly.dto.worker.CompleteVerificationRequest;
import com.kvickly.dto.worker.InitiateVerificationResponse;
import com.kvickly.dto.worker.VerificationStatusResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class WorkerVerificationService {

    public InitiateVerificationResponse initiateDigiLocker(UUID workerId) {

    }

    public VerificationStatusResponse completeVerification(
            UUID workerId,
            UUID verificationId,
            CompleteVerificationRequest request
    ) {

    }

    public VerificationStatusResponse getLatestVerification(UUID workerId) {
    }
}
