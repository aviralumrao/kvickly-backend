package com.kvickly.interfaces.worker;

import com.kvickly.dto.worker.CreateWorkerProfileRequestDto;
import com.kvickly.dto.worker.UpdateWorkerProfileRequestDto;
import com.kvickly.dto.worker.WorkerProfileResponseDto;
import com.kvickly.entity.worker.WorkerProfile;
import jakarta.transaction.Transactional;

import java.util.UUID;

public interface WorkerServiceIntf {

  WorkerProfileResponseDto createProfile(UUID userId, CreateWorkerProfileRequestDto request);

  WorkerProfileResponseDto updateProfile(UUID userId, UpdateWorkerProfileRequestDto updateRequest);

  WorkerProfileResponseDto getProfile(UUID userId);
}
