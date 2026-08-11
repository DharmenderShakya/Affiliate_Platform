package com.affiliate.service.exception;

public class SettingAlreadyExistsException extends RuntimeException {

    public SettingAlreadyExistsException(String settingKey) {
        super("A setting with key '" + settingKey + "' already exists");
    }
}
