package com.kvickly.interfaces.worker;

import com.kvickly.dto.worker.CreateWorkerProfileRequestDto;
import com.kvickly.dto.worker.ProfilePictureResponseDto;
import com.kvickly.dto.worker.UpdateWorkerProfileRequestDto;
import com.kvickly.dto.worker.WorkerProfileResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

public interface WorkerServiceIntf {

  WorkerProfileResponseDto createProfile(UUID userId, CreateWorkerProfileRequestDto request);

  ProfilePictureResponseDto uploadProfilePicture(UUID userId, MultipartFile file) throws IOException;

  WorkerProfileResponseDto updateProfile(UUID userId, UpdateWorkerProfileRequestDto updateRequest);

  WorkerProfileResponseDto getProfile(UUID userId);
}
