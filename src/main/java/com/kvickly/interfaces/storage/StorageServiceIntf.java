package com.kvickly.interfaces.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

public interface StorageServiceIntf {

    String uploadProfilePicture(UUID userId, MultipartFile file) throws IOException;

    String getProfilePictureKey(UUID userId);

    String getPresignedUrl(String objectKey);

    void deleteProfilePicture(String objectKey);
}
