package com.kvickly.controller.worker;

import com.kvickly.dto.worker.CompleteVerificationRequest;
import com.kvickly.dto.worker.InitiateVerificationResponse;
import com.kvickly.dto.worker.VerificationStatusResponse;
import com.kvickly.interfaces.worker.WorkerVerificationServiceIntf;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workers/me/verifications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('WORKER')")
class WorkerVerificationController {

    private final WorkerVerificationServiceIntf workerVerificationService;

    @PostMapping("/digilocker")
    @ResponseStatus(HttpStatus.CREATED)
    InitiateVerificationResponse initiateDigiLocker(@AuthenticationPrincipal Jwt jwt) {
        return workerVerificationService.initiateDigiLocker(UUID.fromString(jwt.getSubject()));
    }

    @PostMapping("/{verificationId}/complete")
    VerificationStatusResponse completeVerification(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID verificationId,
            @Valid @RequestBody CompleteVerificationRequest request
    ) {
        return workerVerificationService.completeVerification(
                UUID.fromString(jwt.getSubject()),
                verificationId,
                request
        );
    }

    @GetMapping("/latest")
    VerificationStatusResponse getLatestVerification(@AuthenticationPrincipal Jwt jwt) {
        return workerVerificationService.getLatestVerification(UUID.fromString(jwt.getSubject()));
    }
}
