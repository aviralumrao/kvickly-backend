package com.kvickly.controller.worker;

import com.kvickly.dto.worker.CreateWorkerProfileRequestDto;
import com.kvickly.dto.worker.UpdateWorkerProfileRequestDto;
import com.kvickly.dto.worker.WorkerProfileResponseDto;
import com.kvickly.interfaces.worker.WorkerServiceIntf;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;


import java.util.UUID;

@RestController
@RequestMapping("/api/v1/worker/profile")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerServiceIntf workerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    WorkerProfileResponseDto createProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateWorkerProfileRequestDto request
    ) {

        String subject = jwt.getSubject();
        assert subject != null;
        return workerService.createProfile(
                UUID.fromString(subject),
                request
        );
    }

    @PatchMapping
    WorkerProfileResponseDto updateProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateWorkerProfileRequestDto request
    ) {
        String subject = jwt.getSubject();
        assert subject != null;
        return workerService.updateProfile(
                UUID.fromString(subject),
                request
        );
    }

    @GetMapping
    WorkerProfileResponseDto getProfile(
            @AuthenticationPrincipal Jwt jwt
    ) {
        String subject = jwt.getSubject();
        assert subject != null;
        return workerService.getProfile(
                UUID.fromString(subject)
        );
    }
}
