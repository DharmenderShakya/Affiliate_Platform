package com.affiliate.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

// accessKeyId/secretAccessKey are optional - when blank, AmazonS3StorageProvider
// falls back to the AWS SDK default credentials provider chain (env vars,
// instance/task role, ~/.aws/credentials, etc.), which is the recommended
// approach for anything other than local development.
@ConfigurationProperties(prefix = "storage.s3")
public record S3StorageProperties(
        String bucket,
        String region,
        String accessKeyId,
        String secretAccessKey,
        String publicUrlPrefix
) {
}
