package com.kvickly.controller.worker;

import com.kvickly.dto.worker.CreateWorkerProfileRequestDto;
import com.kvickly.dto.worker.ProfilePictureResponseDto;
import com.kvickly.dto.worker.UpdateWorkerProfileRequestDto;
import com.kvickly.dto.worker.WorkerProfileResponseDto;
import com.kvickly.interfaces.worker.WorkerServiceIntf;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/worker/profile")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerServiceIntf workerService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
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

    @PostMapping(value = "/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.OK)
    ProfilePictureResponseDto uploadProfilePicture(
            @AuthenticationPrincipal Jwt jwt,
            @RequestPart("file") MultipartFile file
    ) throws IOException {
        String subject = jwt.getSubject();
        assert subject != null;
        return workerService.uploadProfilePicture(UUID.fromString(subject), file);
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
