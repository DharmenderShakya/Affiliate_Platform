package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.SettingAuditLogResponse;
import com.affiliate.service.entity.SettingAuditLog;
import com.affiliate.service.entity.User;
import org.springframework.stereotype.Component;

@Component
public class SettingAuditLogMapper {

    public SettingAuditLogResponse toResponse(SettingAuditLog log) {
        User changedBy = log.getChangedBy();
        return new SettingAuditLogResponse(
                log.getId(),
                log.getSettingKey(),
                log.getAction(),
                log.getOldValue(),
                log.getNewValue(),
                changedBy != null ? changedBy.getId() : null,
                changedBy != null ? changedBy.getFirstName() + " " + changedBy.getLastName() : null,
                log.getCreatedAt()
        );
    }
}
