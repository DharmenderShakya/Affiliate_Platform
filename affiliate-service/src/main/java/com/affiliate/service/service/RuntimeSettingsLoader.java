package com.affiliate.service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

// The ergonomic, typed facade other modules (AI, Media, SEO, Email, ...)
// actually use to read configuration at runtime, instead of calling
// SettingService.getSettingValue directly and hand-rolling parsing/fallback
// everywhere. Every read goes through the same cached lookup, so this adds
// no extra I/O over calling getSettingValue directly - just type coercion
// and graceful degradation.
//
// Deliberately never throws for a missing/malformed value: a misconfigured
// or not-yet-set setting falls back to the caller-supplied default rather
// than taking down whatever feature happens to read it (e.g. an image
// upload shouldn't fail outright just because media.max_upload_size_mb was
// left blank).
@Component
@RequiredArgsConstructor
@Slf4j
public class RuntimeSettingsLoader {

    private final SettingService settingService;
    private final ObjectMapper objectMapper;

    public String getString(String settingKey, String fallback) {
        String value = readRaw(settingKey);
        return value != null ? value : fallback;
    }

    public int getInt(String settingKey, int fallback) {
        String value = readRaw(settingKey);
        if (value == null) {
            return fallback;
        }
        try {
            return (int) Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            log.warn("Setting '{}' value '{}' is not a valid number - using fallback {}", settingKey, value, fallback);
            return fallback;
        }
    }

    public long getLong(String settingKey, long fallback) {
        String value = readRaw(settingKey);
        if (value == null) {
            return fallback;
        }
        try {
            return (long) Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            log.warn("Setting '{}' value '{}' is not a valid number - using fallback {}", settingKey, value, fallback);
            return fallback;
        }
    }

    public double getDouble(String settingKey, double fallback) {
        String value = readRaw(settingKey);
        if (value == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            log.warn("Setting '{}' value '{}' is not a valid number - using fallback {}", settingKey, value, fallback);
            return fallback;
        }
    }

    public boolean getBoolean(String settingKey, boolean fallback) {
        String value = readRaw(settingKey);
        if (value == null) {
            return fallback;
        }
        if (value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }
        log.warn("Setting '{}' value '{}' is not a valid boolean - using fallback {}", settingKey, value, fallback);
        return fallback;
    }

    /** Parses a JSON-type setting's value into the given type; returns fallback if missing or malformed. */
    public <T> T getJson(String settingKey, Class<T> type, T fallback) {
        String value = readRaw(settingKey);
        if (value == null) {
            return fallback;
        }
        try {
            return objectMapper.readValue(value, type);
        } catch (Exception ex) {
            log.warn("Setting '{}' value is not valid JSON for type {} - using fallback", settingKey, type.getSimpleName());
            return fallback;
        }
    }

    /** Comma-separated value setting (e.g. media.allowed_file_types) as a trimmed list. */
    public List<String> getList(String settingKey, List<String> fallback) {
        String value = readRaw(settingKey);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private String readRaw(String settingKey) {
        try {
            return settingService.getSettingValue(settingKey);
        } catch (RuntimeException ex) {
            log.warn("Failed to read setting '{}': {}", settingKey, ex.getMessage());
            return null;
        }
    }
}
