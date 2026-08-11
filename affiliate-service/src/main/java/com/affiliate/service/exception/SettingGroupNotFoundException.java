package com.affiliate.service.exception;

public class SettingGroupNotFoundException extends RuntimeException {

    public SettingGroupNotFoundException(Long id) {
        super("No setting group found with id '" + id + "'");
    }

    public SettingGroupNotFoundException(String groupName) {
        super("No setting group found with name '" + groupName + "'");
    }
}
