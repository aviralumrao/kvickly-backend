package com.kvickly.mapper.worker;

import com.kvickly.dto.worker.WorkerProfileResponseDto;
import com.kvickly.entity.worker.WorkerProfile;
import org.springframework.stereotype.Component;

@Component
public class WorkerProfileMapper {

    public WorkerProfileResponseDto toResponse(WorkerProfile profile) {
        return new WorkerProfileResponseDto(
                profile.getUser().getName(),
                profile.getGender(),
                profile.getDateOfBirth(),
                profile.getProfilePictureUrl(),
                profile.getAlternateMobileNumber(),
                profile.getEmailId(),
                profile.getBio(),
                profile.getAddress(),
                profile.getPincode(),
                profile.getState(),
                profile.getCity()
        );
    }
}
