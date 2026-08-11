package com.affiliate.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

// secret is normalized to a 256-bit AES key via SHA-256 (see
// SettingEncryptionService), so any length string works, but it must still
// be kept genuinely secret and stable - rotating it makes every previously
// encrypted setting value undecryptable.
@ConfigurationProperties(prefix = "settings.encryption")
public record SettingEncryptionProperties(String secret) {
}
