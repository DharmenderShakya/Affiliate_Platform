package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.SettingResponse;
import com.affiliate.service.entity.ApplicationSetting;
import com.affiliate.service.entity.SettingGroup;
import com.affiliate.service.entity.User;
import org.springframework.stereotype.Component;

@Component
public class SettingMapper {

    private static final String MASKED_VALUE = "********";

    // encrypted settings never expose their real (or even ciphertext) value
    // over the API - a fixed mask, not derived from the real value's length,
    // so response payloads/logs never leak anything about the secret.
    public SettingResponse toResponse(ApplicationSetting setting) {
        SettingGroup group = setting.getSettingGroup();
        User createdBy = setting.getCreatedBy();
        User updatedBy = setting.getUpdatedBy();

        String value = setting.isEncrypted() ? mask(setting.getSettingValue()) : setting.getSettingValue();
        String defaultValue = setting.isEncrypted() ? mask(setting.getDefaultValue()) : setting.getDefaultValue();

        return new SettingResponse(
                setting.getUuid(),
                group != null ? group.getUuid() : null,
                group != null ? group.getGroupName() : null,
                setting.getSettingKey(),
                setting.getSettingLabel(),
                value,
                defaultValue,
                setting.getSettingType(),
                setting.isRequired(),
                setting.isEditable(),
                setting.isEncrypted(),
                setting.getPlaceholder(),
                setting.getHelpText(),
                setting.getDisplayOrder(),
                setting.isActive(),
                createdBy != null ? createdBy.getId() : null,
                createdBy != null ? createdBy.getFirstName() + " " + createdBy.getLastName() : null,
                updatedBy != null ? updatedBy.getId() : null,
                updatedBy != null ? updatedBy.getFirstName() + " " + updatedBy.getLastName() : null,
                setting.getCreatedAt(),
                setting.getUpdatedAt()
        );
    }

    private String mask(String value) {
        return value != null && !value.isBlank() ? MASKED_VALUE : value;
    }
}
