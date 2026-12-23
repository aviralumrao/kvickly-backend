package com.kvickly.service.worker;

import com.kvickly.dto.worker.CreateWorkerProfileRequestDto;
import com.kvickly.dto.worker.ProfilePictureResponseDto;
import com.kvickly.dto.worker.UpdateWorkerProfileRequestDto;
import com.kvickly.dto.worker.WorkerProfileResponseDto;
import com.kvickly.entity.user.Role;
import com.kvickly.entity.user.Status;
import com.kvickly.entity.user.User;
import com.kvickly.entity.worker.WorkerAvailabilityStatus;
import com.kvickly.entity.worker.WorkerProfile;
import com.kvickly.entity.worker.WorkerVerificationStatus;
import com.kvickly.exception.ApiException;
import com.kvickly.interfaces.storage.StorageServiceIntf;
import com.kvickly.mapper.worker.WorkerProfileMapper;
import com.kvickly.repository.user.UserRepository;
import com.kvickly.repository.worker.WorkerProfileRepository;
import com.kvickly.interfaces.worker.WorkerServiceIntf;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkerService implements WorkerServiceIntf {

    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final WorkerProfileMapper workerProfileMapper;
    private final StorageServiceIntf storageService;

    private final Clock clock;

    @Override
    @Transactional
    public WorkerProfileResponseDto createProfile(
            UUID userId, CreateWorkerProfileRequestDto request) {

        User user = loadWorker(userId);

        if (user.getStatus() != Status.PENDING_VERIFICATION) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "PROFILE_CREATION_NOT_ALLOWED",
                    "Profile creation is only for unverified accounts"
            );
        }

        if (workerProfileRepository.existsById(userId)) {
            throw new ApiException(
                    HttpStatus.CONFLICT, "USER_ALREADY_EXISTS", "Worker Profile already exists");
        }

        if (!checkAge(request.dateOfBirth())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_WORKER_DATE_OF_BIRTH",
                    "Date of birth does not meet the worker age requirements"
            );
        }

        String objectKey = storageService.getProfilePictureKey(userId);

        user.setName(request.name());

        WorkerProfile profile =
                WorkerProfile.builder()
                        .user(user)
                        .availabilityStatus(WorkerAvailabilityStatus.OFFLINE)
                        .verificationStatus(WorkerVerificationStatus.PROFILE_COMPLETED)
                        .gender(request.gender())
                        .dateOfBirth(request.dateOfBirth())
                        .profilePictureUrl(objectKey)
                        .alternateMobileNumber(request.alternateMobileNumber())
                        .emailId(request.emailId())
                        .bio(request.bio())
                        .address(request.address())
                        .pincode(request.pincode())
                        .state(request.state())
                        .city(request.city())
                        .rating(BigDecimal.ZERO)
                        .servicesCompleted(0)
                        .servicesRejected(0)
                        .servicesAccepted(0)
                        .totalEarnings(BigDecimal.ZERO)
                        .build();

        WorkerProfile savedProfile = workerProfileRepository.save(profile);
        return toResponse(savedProfile);
    }

    private boolean checkAge(@NotNull @Past LocalDate dob) {
        final int MIN_AGE = 18;
        final int MAX_AGE = 100;

        LocalDate today = LocalDate.now(clock);
        if (dob.isAfter(today.minusYears(MIN_AGE))
                || dob.isBefore(today.minusYears(MAX_AGE))) {
            return false;
        }
        return true;
    }

    @Override
    @Transactional
    public ProfilePictureResponseDto uploadProfilePicture(UUID userId, MultipartFile file) throws IOException {
        loadWorker(userId);
        String objectKey = storageService.uploadProfilePicture(userId, file);
        return new ProfilePictureResponseDto(storageService.getPresignedUrl(objectKey));
    }

    @Override
    @Transactional
    public WorkerProfileResponseDto updateProfile(
            UUID userId, UpdateWorkerProfileRequestDto request) {
        loadWorker(userId);

        WorkerProfile profile =
                workerProfileRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                             new ApiException(
                                                     HttpStatus.NOT_FOUND, "WORKER_NOT_FOUND",
                                                     "Worker Profile Not Found"
                                             ));

        if (request.alternateMobileNumber() != null) {
            profile.setAlternateMobileNumber(request.alternateMobileNumber());
        }

        if (request.emailId() != null) {
            profile.setEmailId(request.emailId());
        }

        if (request.bio() != null) {
            profile.setBio(request.bio());
        }

        WorkerProfile updatedProfile = workerProfileRepository.save(profile);
        return toResponse(updatedProfile);
    }

    @Override
    public WorkerProfileResponseDto getProfile(UUID userId) {
        loadWorker(userId);

        WorkerProfile profile =
                workerProfileRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                             new ApiException(
                                                     HttpStatus.NOT_FOUND, "WORKER_PROFILE_NOT_FOUND",
                                                     "Worker profile not found"
                                             ));

        return toResponse(profile);
    }

    private WorkerProfileResponseDto toResponse(WorkerProfile profile) {
        return workerProfileMapper.toResponse(
                profile, storageService.getPresignedUrl(profile.getProfilePictureUrl()));
    }

    public User loadWorker(UUID userId) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

        if (user.getStatus() == Status.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_SUSPENDED", "Account is suspended");
        }

        if (user.getRole() != Role.WORKER) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN, "WORKER_ACCOUNT_REQUIRED", "Login as a worker first");
        }

        return user;
    }
}
