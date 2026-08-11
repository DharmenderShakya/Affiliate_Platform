package com.affiliate.service.exception;

public class SettingGroupAlreadyExistsException extends RuntimeException {

    public SettingGroupAlreadyExistsException(String groupName) {
        super("A setting group named '" + groupName + "' already exists");
    }
}
