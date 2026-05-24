package org.beaconfire.application.service;

import org.beaconfire.application.exception.UploadFailedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.s3.region}")
    private String region;

    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String uploadFile(MultipartFile file) {
        String sanitized = sanitizeFilename(file.getOriginalFilename());
        // unique file name
        String key = UUID.randomUUID() + "_" + sanitized;

        try {
            // AWS SDK v2
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .build();
            s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));
        } catch (IOException e) {
            throw new UploadFailedException("Failed to upload file: " + file.getOriginalFilename(), e);
        }

        return "https://" + bucketName + ".s3." + region + ".amazonaws.com/" + key;
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.trim().isEmpty()) return "file";
        return filename.trim()
                // more than 1 space -> _
                .replaceAll("\\s+", "_")
                // ^ reverse -> allow a-z, A-Z, 0-9...
                .replaceAll("[^a-zA-Z0-9._-]", "");
    }
}
