package com.affiliate.service.service.impl;

import com.affiliate.service.config.S3StorageProperties;
import com.affiliate.service.entity.StorageProvider;
import com.affiliate.service.exception.MediaStorageException;
import com.affiliate.service.service.FileStorageProvider;
import com.affiliate.service.service.StoredFile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.InputStream;
import java.time.Duration;

// The S3Client is built lazily (not in the constructor) so that an app
// running with a different activeProvider (e.g. LOCAL) never touches AWS
// region/credential resolution and never fails to start just because this
// bean exists - FileStorageProviderFactory needs every FileStorageProvider
// bean constructed eagerly to populate its strategy map, regardless of
// which one is actually active.
@Component
public class AmazonS3StorageProvider implements FileStorageProvider {

    private static final String DEFAULT_REGION = "us-east-1";

    private final S3StorageProperties properties;
    private volatile S3Client client;
    private volatile S3Presigner presigner;

    public AmazonS3StorageProvider(S3StorageProperties properties) {
        this.properties = properties;
    }

    @Override
    public StorageProvider getProviderType() {
        return StorageProvider.S3;
    }

    @Override
    public StoredFile store(String storagePath, byte[] content, String mimeType) {
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(requireBucket())
                    .key(storagePath)
                    .contentType(mimeType)
                    .build();
            client().putObject(request, RequestBody.fromBytes(content));
            return new StoredFile(storagePath, getPublicUrl(storagePath));
        } catch (S3Exception ex) {
            throw new MediaStorageException("Failed to upload file to S3 at '" + storagePath + "'", ex);
        }
    }

    @Override
    public InputStream retrieve(String storagePath) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(requireBucket())
                    .key(storagePath)
                    .build();
            return client().getObject(request);
        } catch (S3Exception ex) {
            throw new MediaStorageException("Failed to read file from S3 at '" + storagePath + "'", ex);
        }
    }

    @Override
    public void delete(String storagePath) {
        try {
            client().deleteObject(DeleteObjectRequest.builder()
                    .bucket(requireBucket())
                    .key(storagePath)
                    .build());
        } catch (S3Exception ex) {
            throw new MediaStorageException("Failed to delete file from S3 at '" + storagePath + "'", ex);
        }
    }

    @Override
    public String generateTemporaryUrl(String storagePath, long expirySeconds) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(requireBucket())
                    .key(storagePath)
                    .build();
            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofSeconds(expirySeconds))
                    .getObjectRequest(getObjectRequest)
                    .build();
            PresignedGetObjectRequest presigned = presigner().presignGetObject(presignRequest);
            return presigned.url().toString();
        } catch (S3Exception ex) {
            throw new MediaStorageException("Failed to presign S3 URL for '" + storagePath + "'", ex);
        }
    }

    @Override
    public String getPublicUrl(String storagePath) {
        if (properties.publicUrlPrefix() != null && !properties.publicUrlPrefix().isBlank()) {
            String prefix = properties.publicUrlPrefix().endsWith("/")
                    ? properties.publicUrlPrefix().substring(0, properties.publicUrlPrefix().length() - 1)
                    : properties.publicUrlPrefix();
            return prefix + "/" + storagePath;
        }
        return "https://" + requireBucket() + ".s3." + regionOrDefault() + ".amazonaws.com/" + storagePath;
    }

    private String requireBucket() {
        if (properties.bucket() == null || properties.bucket().isBlank()) {
            throw new MediaStorageException("storage.s3.bucket is not configured");
        }
        return properties.bucket();
    }

    private String regionOrDefault() {
        return properties.region() != null && !properties.region().isBlank() ? properties.region() : DEFAULT_REGION;
    }

    private S3Client client() {
        S3Client local = client;
        if (local == null) {
            synchronized (this) {
                local = client;
                if (local == null) {
                    local = S3Client.builder()
                            .region(Region.of(regionOrDefault()))
                            .credentialsProvider(credentialsProvider())
                            .build();
                    client = local;
                }
            }
        }
        return local;
    }

    private S3Presigner presigner() {
        S3Presigner local = presigner;
        if (local == null) {
            synchronized (this) {
                local = presigner;
                if (local == null) {
                    local = S3Presigner.builder()
                            .region(Region.of(regionOrDefault()))
                            .credentialsProvider(credentialsProvider())
                            .build();
                    presigner = local;
                }
            }
        }
        return local;
    }

    private AwsCredentialsProvider credentialsProvider() {
        return properties.accessKeyId() != null && !properties.accessKeyId().isBlank()
                ? StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(properties.accessKeyId(), properties.secretAccessKey()))
                : DefaultCredentialsProvider.create();
    }
}
