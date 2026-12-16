package com.kvickly.service.storage;

import com.kvickly.config.aws.S3ConfigProperties;
import com.kvickly.exception.ApiException;
import com.kvickly.interfaces.storage.StorageServiceIntf;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StorageService implements StorageServiceIntf {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final S3ConfigProperties props;

    @Override
    public String uploadProfilePicture(UUID userId, MultipartFile file) throws IOException {

        validateFile(file);

        String objectKey = getProfilePictureKey(userId);

        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(props.bucket())
                .key(objectKey)
                .contentType(file.getContentType())
                .contentLength(file.getSize())
                .build();

        s3Client.putObject(putRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

        log.info("Uploaded profile picture for the user {}", userId);
        return objectKey;

    }

    @Override
    public String getProfilePictureKey(UUID userId) {
        return props.profilePictures().prefix() + userId;
    }


    @Override
    public String getPresignedUrl(String objectKey) {

        if (objectKey == null) {
            return null;
        }
        GetObjectRequest getRequest = GetObjectRequest
                .builder()
                .bucket(props.bucket())
                .key(objectKey)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest
                .builder()
                .signatureDuration(java.time.Duration.ofMinutes(props.presignedUrlExpirationMinutes()))
                .getObjectRequest(getRequest)
                .build();

        PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
        return presignedRequest.url().toString();

    }

    @Override
    public void deleteProfilePicture(String objectKey) {
        if (objectKey == null) {
            return;
        }

        s3Client.deleteObject(DeleteObjectRequest.builder()
                                      .bucket(props.bucket())
                                      .key(objectKey)
                                      .build());
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EMPTY_FILE", "File is empty");
        }

        long maxBytes = (long) props.profilePictures().maxSizeMb() * 1024L * 1024L;
        if (file.getSize() > maxBytes) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST, "FILE_TOO_LARGE",
                    "File size exceeds " + props.profilePictures().maxSizeMb() + " MB limit"
            );
        }

        String contentType = file.getContentType();
        if (contentType == null || !props.profilePictures().allowedTypes().contains(contentType)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST, "INVALID_FILE_TYPE",
                    "Allowed types: " + String.join(", ", props.profilePictures().allowedTypes())
            );
        }
    }
}
