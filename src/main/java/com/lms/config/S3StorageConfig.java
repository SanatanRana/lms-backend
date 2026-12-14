package com.lms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

/**
 * Configures an S3-compatible client (works with Supabase Storage, Cloudflare R2, Backblaze B2, MinIO, etc.).
 */
@Configuration
public class S3StorageConfig {

    @Value("${storage.s3.endpoint:}")
    private String endpoint;

    @Value("${storage.s3.region:us-east-1}")
    private String region;

    @Value("${storage.s3.access-key:}")
    private String accessKey;

    @Value("${storage.s3.secret-key:}")
    private String secretKey;

    @Bean
    public S3Client s3Client() {
        if (endpoint == null || endpoint.trim().isEmpty()
                || accessKey == null || accessKey.trim().isEmpty()
                || secretKey == null || secretKey.trim().isEmpty()) {
            System.err.println("WARNING: S3 storage credentials are not configured. File upload features will be disabled.");
            return null;
        }
        try {
            return S3Client.builder()
                    .endpointOverride(URI.create(endpoint.trim()))
                    .region(Region.of(region.trim()))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(accessKey.trim(), secretKey.trim())))
                    .serviceConfiguration(S3Configuration.builder()
                            .pathStyleAccessEnabled(true)
                            .build())
                    .build();
        } catch (Exception e) {
            System.err.println("WARNING: Failed to initialize S3Client: " + e.getMessage());
            return null;
        }
    }
}
