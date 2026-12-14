package com.lms.modules.course.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

/**
 * Uploads course media and live session recordings to any S3-compatible bucket
 * (e.g., Supabase Storage or Cloudflare R2) and returns a publicly accessible URL.
 */
@Service
public class S3StorageService {

    @Autowired(required = false)
    private S3Client s3Client;

    @Value("${storage.s3.bucket-name:}")
    private String bucketName;

    @Value("${storage.public-url:}")
    private String publicBaseUrl;

    public String uploadFile(MultipartFile file) throws IOException {
        if (s3Client == null || bucketName == null || bucketName.isBlank()) {
            throw new IllegalStateException(
                    "Cloud storage is not configured. Please set S3_ENDPOINT, S3_ACCESS_KEY, S3_SECRET_KEY, and S3_BUCKET_NAME.");
        }
        if (publicBaseUrl == null || publicBaseUrl.isBlank()) {
            throw new IllegalStateException(
                    "Public storage URL is not configured. Please set STORAGE_PUBLIC_URL.");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String key = UUID.randomUUID() + extension;

        PutObjectRequest.Builder requestBuilder = PutObjectRequest.builder()
                .bucket(bucketName.trim())
                .key(key);

        if (file.getContentType() != null && !file.getContentType().isBlank()) {
            requestBuilder.contentType(file.getContentType());
        }

        s3Client.putObject(
                requestBuilder.build(),
                RequestBody.fromInputStream(file.getInputStream(), file.getSize())
        );

        String base = publicBaseUrl.trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/" + key;
    }
}
