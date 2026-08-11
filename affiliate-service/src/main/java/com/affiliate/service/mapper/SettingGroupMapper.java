package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.SettingGroupResponse;
import com.affiliate.service.entity.SettingGroup;
import org.springframework.stereotype.Component;

@Component
public class SettingGroupMapper {

    public SettingGroupResponse toResponse(SettingGroup group) {
        return new SettingGroupResponse(
                group.getUuid(),
                group.getGroupName(),
                group.getDescription(),
                group.getDisplayOrder(),
                group.isActive(),
                group.getCreatedAt(),
                group.getUpdatedAt()
        );
    }
}
