package com.kvickly.service.worker;

import com.kvickly.dto.worker.CompleteVerificationRequest;
import com.kvickly.dto.worker.InitiateVerificationResponse;
import com.kvickly.dto.worker.VerificationStatusResponse;
import com.kvickly.interfaces.worker.WorkerVerificationServiceIntf;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class WorkerVerificationService implements WorkerVerificationServiceIntf {

    @Override
    public InitiateVerificationResponse initiateDigiLocker(UUID workerId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public VerificationStatusResponse completeVerification(
            UUID workerId,
            UUID verificationId,
            CompleteVerificationRequest request
    ) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public VerificationStatusResponse getLatestVerification(UUID workerId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
