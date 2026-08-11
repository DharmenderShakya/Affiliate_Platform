package com.affiliate.service.security;

import com.affiliate.service.config.SettingEncryptionProperties;
import com.affiliate.service.exception.SettingEncryptionException;
import com.affiliate.service.util.EncryptionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Thin, settings-specific wrapper over the generic EncryptionUtil: supplies
// the key (from settings.encryption.secret) and translates low-level crypto
// failures into SettingEncryptionException so GlobalExceptionHandler can map
// them to a proper HTTP response.
@Component
@RequiredArgsConstructor
public class SettingEncryptionService {

    private static final String INSECURE_DEFAULT_SECRET = "insecure-default-settings-encryption-secret";

    private final SettingEncryptionProperties properties;

    public String encrypt(String plainText) {
        try {
            return EncryptionUtil.encrypt(plainText, secret());
        } catch (IllegalStateException ex) {
            throw new SettingEncryptionException("Failed to encrypt setting value", ex.getCause());
        }
    }

    public String decrypt(String encoded) {
        try {
            return EncryptionUtil.decrypt(encoded, secret());
        } catch (IllegalStateException ex) {
            throw new SettingEncryptionException("Failed to decrypt setting value", ex.getCause());
        }
    }

    private String secret() {
        return properties.secret() != null && !properties.secret().isBlank()
                ? properties.secret()
                : INSECURE_DEFAULT_SECRET;
    }
}
