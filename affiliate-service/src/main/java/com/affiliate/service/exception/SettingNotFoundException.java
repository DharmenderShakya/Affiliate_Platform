package com.affiliate.service.exception;

import java.util.UUID;

public class SettingNotFoundException extends RuntimeException {

    public SettingNotFoundException(UUID id) {
        super("No setting found with id '" + id + "'");
    }

    public SettingNotFoundException(String settingKey) {
        super("No setting found with key '" + settingKey + "'");
    }
}
