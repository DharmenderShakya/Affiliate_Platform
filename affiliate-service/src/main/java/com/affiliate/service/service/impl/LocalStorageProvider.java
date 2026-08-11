package com.affiliate.service.service.impl;

import com.affiliate.service.config.LocalStorageProperties;
import com.affiliate.service.entity.StorageProvider;
import com.affiliate.service.exception.MediaStorageException;
import com.affiliate.service.service.FileStorageProvider;
import com.affiliate.service.service.StoredFile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public class LocalStorageProvider implements FileStorageProvider {

    private static final String DEFAULT_BASE_PATH = "./uploads/media";
    private static final String DEFAULT_PUBLIC_URL_PREFIX = "/media";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final LocalStorageProperties properties;

    @Override
    public StorageProvider getProviderType() {
        return StorageProvider.LOCAL;
    }

    @Override
    public StoredFile store(String storagePath, byte[] content, String mimeType) {
        try {
            Path target = resolvePath(storagePath);
            Files.createDirectories(target.getParent());
            Files.write(target, content);
            return new StoredFile(storagePath, getPublicUrl(storagePath));
        } catch (IOException ex) {
            throw new MediaStorageException("Failed to store file locally at '" + storagePath + "'", ex);
        }
    }

    @Override
    public InputStream retrieve(String storagePath) {
        try {
            return Files.newInputStream(resolvePath(storagePath));
        } catch (IOException ex) {
            throw new MediaStorageException("Failed to read local file at '" + storagePath + "'", ex);
        }
    }

    @Override
    public void delete(String storagePath) {
        try {
            Files.deleteIfExists(resolvePath(storagePath));
        } catch (IOException ex) {
            throw new MediaStorageException("Failed to delete local file at '" + storagePath + "'", ex);
        }
    }

    @Override
    public String getPublicUrl(String storagePath) {
        String prefix = properties.publicUrlPrefix() != null && !properties.publicUrlPrefix().isBlank()
                ? properties.publicUrlPrefix()
                : DEFAULT_PUBLIC_URL_PREFIX;
        String normalizedPrefix = prefix.endsWith("/") ? prefix.substring(0, prefix.length() - 1) : prefix;
        String normalizedPath = storagePath.startsWith("/") ? storagePath : "/" + storagePath;
        return normalizedPrefix + normalizedPath;
    }

    // No native presigning for local disk - signs storagePath + expiry with
    // an HMAC over storage.local.signed-url-secret. There's no verification
    // endpoint yet to actually enforce this signature on a GET; the token is
    // well-formed and ready for one (a later, controller-layer concern).
    @Override
    public String generateTemporaryUrl(String storagePath, long expirySeconds) {
        long expiresAt = Instant.now().getEpochSecond() + expirySeconds;
        String signature = sign(storagePath, expiresAt);
        String separator = getPublicUrl(storagePath).contains("?") ? "&" : "?";
        return getPublicUrl(storagePath) + separator + "expires=" + expiresAt + "&signature=" + signature;
    }

    private String sign(String storagePath, long expiresAt) {
        String secret = properties.signedUrlSecret() != null && !properties.signedUrlSecret().isBlank()
                ? properties.signedUrlSecret()
                : "insecure-default-local-signed-url-secret";
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] signatureBytes = mac.doFinal((storagePath + ":" + expiresAt).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException ex) {
            throw new MediaStorageException("Failed to sign temporary URL for '" + storagePath + "'", ex);
        }
    }

    // Resolves against the configured base path and rejects anything that
    // would escape it (defense-in-depth against path traversal, even though
    // storagePath is always built by MediaServiceImpl, not taken from raw
    // user input).
    private Path resolvePath(String storagePath) {
        String basePath = properties.basePath() != null && !properties.basePath().isBlank()
                ? properties.basePath()
                : DEFAULT_BASE_PATH;
        Path base = Path.of(basePath).normalize().toAbsolutePath();
        String relativePath = storagePath.startsWith("/") ? storagePath.substring(1) : storagePath;
        Path resolved = base.resolve(relativePath).normalize();
        if (!resolved.startsWith(base)) {
            throw new MediaStorageException("Resolved storage path escapes the configured base path: " + storagePath);
        }
        return resolved;
    }
}
