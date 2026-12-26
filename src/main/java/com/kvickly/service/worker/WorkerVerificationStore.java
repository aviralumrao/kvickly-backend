package com.kvickly.service.worker;

import com.kvickly.entity.user.Status;
import com.kvickly.entity.user.User;
import com.kvickly.entity.worker.VerificationAttemptStatus;
import com.kvickly.entity.worker.WorkerProfile;
import com.kvickly.entity.worker.WorkerVerification;
import com.kvickly.entity.worker.WorkerVerificationStatus;
import com.kvickly.exception.ApiException;
import com.kvickly.interfaces.worker.DigiLockerClient.DigiLockerAadhaarData;
import com.kvickly.interfaces.worker.DigiLockerClient.DigiLockerSession;
import com.kvickly.repository.user.UserRepository;
import com.kvickly.repository.worker.WorkerProfileRepository;
import com.kvickly.repository.worker.WorkerVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class WorkerVerificationStore {

    private static final DateTimeFormatter AADHAAR_DOB_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final WorkerVerificationRepository verificationRepository;
    private final Clock clock;

    void validateCanInitiate(UUID workerId) {
        User user = userRepository.findById(workerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

        if (user.getStatus() == Status.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "Account is suspended");
        }

        WorkerProfile profile = workerProfileRepository.findById(workerId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "WORKER_PROFILE_NOT_FOUND",
                        "Worker profile not found"
                ));

        if (profile.getVerificationStatus() == WorkerVerificationStatus.VERIFIED) {
            throw new ApiException(HttpStatus.CONFLICT, "ALREADY_VERIFIED", "Worker is already verified");
        }
    }

    @Transactional
    WorkerVerification createAttempt(UUID workerId, String provider, DigiLockerSession session) {
        WorkerVerification verification = new WorkerVerification();
        verification.setWorkerId(workerId);
        verification.setProvider(provider);
        verification.setProviderRequestId(session.id());
        verification.setStatus(VerificationAttemptStatus.INITIATED);
        verification.setValidUpto(session.validUpto());
        return verificationRepository.save(verification);
    }

    WorkerVerification getOwnedAttempt(UUID workerId, UUID verificationId) {
        return verificationRepository.findByIdAndWorkerId(verificationId, workerId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "VERIFICATION_NOT_FOUND",
                        "Verification attempt not found"
                ));
    }

    WorkerVerification getLatest(UUID workerId) {
        return verificationRepository.findTopByWorkerIdOrderByCreatedAtDesc(workerId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "VERIFICATION_NOT_FOUND",
                        "No verification attempts found"
                ));
    }

    @Transactional
    WorkerVerification markStatus(UUID verificationId, VerificationAttemptStatus status, String scopes, String reason) {
        WorkerVerification verification = verificationRepository.findById(verificationId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "VERIFICATION_NOT_FOUND",
                        "Verification attempt not found"
                ));
        verification.setStatus(status);
        verification.setConsentedScopes(scopes);
        verification.setRejectionReason(truncate(reason, 255));
        verification.setCompletedAt(Instant.now(clock));
        return verificationRepository.save(verification);
    }

    @Transactional
    WorkerVerification finalizeWithAadhaar(
            UUID workerId,
            UUID verificationId,
            String scopes,
            DigiLockerAadhaarData aadhaar
    ) {
        WorkerVerification verification = getOwnedAttempt(workerId, verificationId);
        User user = userRepository.findById(workerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
        WorkerProfile profile = workerProfileRepository.findById(workerId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "WORKER_PROFILE_NOT_FOUND",
                        "Worker profile not found"
                ));

        LocalDate parsedDob = parseDob(aadhaar.dateOfBirth());
        Instant now = Instant.now(clock);

        verification.setConsentedScopes(scopes);
        verification.setVerifiedName(truncate(aadhaar.name(), 128));
        verification.setVerifiedDob(parsedDob);
        verification.setVerifiedGender(truncate(aadhaar.gender(), 16));
        verification.setMaskedAadhaar(truncate(aadhaar.maskedNumber(), 32));
        verification.setSignatureVerified(aadhaar.signatureVerified());
        verification.setCompletedAt(now);

        String mismatchReason = evaluateMismatch(aadhaar, parsedDob, user, profile);
        if (mismatchReason == null) {
            verification.setStatus(VerificationAttemptStatus.VERIFIED);
            verification.setRejectionReason(null);
            profile.setVerificationStatus(WorkerVerificationStatus.VERIFIED);
            profile.setVerifiedAt(now);
        } else {
            verification.setStatus(VerificationAttemptStatus.MANUAL_REVIEW);
            verification.setRejectionReason(truncate(mismatchReason, 255));
            profile.setVerificationStatus(WorkerVerificationStatus.PENDING_VERIFICATION);
        }

        workerProfileRepository.save(profile);
        return verificationRepository.save(verification);
    }

    private static String evaluateMismatch(
            DigiLockerAadhaarData aadhaar,
            LocalDate parsedDob,
            User user,
            WorkerProfile profile
    ) {
        if (!aadhaar.signatureVerified()) {
            return "Aadhaar digital signature could not be verified";
        }
        if (parsedDob == null || !parsedDob.equals(profile.getDateOfBirth())) {
            return "Date of birth does not match worker profile";
        }
        if (!normalizeGender(aadhaar.gender()).equals(normalizeGender(profile.getGender()))) {
            return "Gender does not match worker profile";
        }
        if (!normalizeName(aadhaar.name()).equals(normalizeName(user.getName()))) {
            return "Name does not match worker profile";
        }
        return null;
    }

    private static LocalDate parseDob(String rawDob) {
        if (rawDob == null || rawDob.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(rawDob.trim(), AADHAAR_DOB_FORMAT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static String normalizeGender(String gender) {
        if (gender == null) {
            return "";
        }
        String value = gender.trim().toUpperCase(Locale.ROOT);
        if ("M".equals(value) || "MALE".equals(value)) {
            return "MALE";
        }
        if ("F".equals(value) || "FEMALE".equals(value)) {
            return "FEMALE";
        }
        return value;
    }

    private static String normalizeName(String name) {
        if (name == null) {
            return "";
        }
        return name.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private static String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
