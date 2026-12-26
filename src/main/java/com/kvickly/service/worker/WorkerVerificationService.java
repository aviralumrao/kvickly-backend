package com.kvickly.service.worker;

import com.kvickly.dto.worker.CompleteVerificationRequest;
import com.kvickly.dto.worker.InitiateVerificationResponse;
import com.kvickly.dto.worker.VerificationStatusResponse;
import com.kvickly.entity.worker.VerificationAttemptStatus;
import com.kvickly.entity.worker.WorkerVerification;
import com.kvickly.exception.ApiException;
import com.kvickly.interfaces.worker.DigiLockerClient;
import com.kvickly.interfaces.worker.DigiLockerClient.DigiLockerAadhaarData;
import com.kvickly.interfaces.worker.DigiLockerClient.DigiLockerSession;
import com.kvickly.interfaces.worker.DigiLockerClient.DigiLockerStatus;
import com.kvickly.interfaces.worker.WorkerVerificationServiceIntf;
import com.kvickly.mapper.worker.WorkerVerificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkerVerificationService implements WorkerVerificationServiceIntf {

    private final DigiLockerClient digiLockerClient;
    private final WorkerVerificationStore verificationStore;
    private final WorkerVerificationMapper verificationMapper;
    private final Clock clock;

    @Override
    public InitiateVerificationResponse initiateDigiLocker(UUID workerId) {
        verificationStore.validateCanInitiate(workerId);

        DigiLockerSession session = digiLockerClient.createRequest();
        WorkerVerification saved = verificationStore.createAttempt(
                workerId,
                digiLockerClient.providerName(),
                session
        );

        return verificationMapper.toInitiateResponse(saved, session.url());
    }

    @Override
    public VerificationStatusResponse completeVerification(
            UUID workerId,
            UUID verificationId,
            CompleteVerificationRequest request
    ) {
        WorkerVerification attempt = verificationStore.getOwnedAttempt(workerId, verificationId);
        if (isTerminal(attempt.getStatus())) {
            return verificationMapper.toStatusResponse(attempt);
        }

        if (attempt.getValidUpto().isBefore(Instant.now(clock))) {
            WorkerVerification expired = verificationStore.markStatus(
                    verificationId,
                    VerificationAttemptStatus.EXPIRED,
                    request.scope(),
                    "DigiLocker session expired"
            );
            return verificationMapper.toStatusResponse(expired);
        }

        if (!Boolean.TRUE.equals(request.success())) {
            String reason = resolveFailureReason(request);
            WorkerVerification rejected = verificationStore.markStatus(
                    verificationId,
                    VerificationAttemptStatus.REJECTED,
                    request.scope(),
                    reason
            );
            return verificationMapper.toStatusResponse(rejected);
        }

        DigiLockerStatus status = digiLockerClient.getStatus(attempt.getProviderRequestId());
        if ("revoked".equalsIgnoreCase(status.status())) {
            WorkerVerification failed = verificationStore.markStatus(
                    verificationId,
                    VerificationAttemptStatus.FAILED,
                    request.scope(),
                    "DigiLocker token was revoked"
            );
            return verificationMapper.toStatusResponse(failed);
        }
        if (!"authenticated".equalsIgnoreCase(status.status())) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "DIGILOCKER_NOT_AUTHENTICATED",
                    "DigiLocker consent has not been completed"
            );
        }

        DigiLockerAadhaarData aadhaar = digiLockerClient.fetchAadhaar(attempt.getProviderRequestId());
        WorkerVerification finalized = verificationStore.finalizeWithAadhaar(
                workerId,
                verificationId,
                request.scope(),
                aadhaar
        );
        digiLockerClient.revoke(attempt.getProviderRequestId());

        return verificationMapper.toStatusResponse(finalized);
    }

    @Override
    public VerificationStatusResponse getLatestVerification(UUID workerId) {
        WorkerVerification latest = verificationStore.getLatest(workerId);
        return verificationMapper.toStatusResponse(latest);
    }

    private static boolean isTerminal(VerificationAttemptStatus status) {
        return status == VerificationAttemptStatus.VERIFIED
                || status == VerificationAttemptStatus.REJECTED
                || status == VerificationAttemptStatus.MANUAL_REVIEW
                || status == VerificationAttemptStatus.EXPIRED
                || status == VerificationAttemptStatus.FAILED;
    }

    private static String resolveFailureReason(CompleteVerificationRequest request) {
        if (request.errMessage() != null && !request.errMessage().isBlank()) {
            return request.errMessage();
        }
        if (request.errCode() != null && !request.errCode().isBlank()) {
            return request.errCode();
        }
        return "DigiLocker consent was not granted";
    }
}
