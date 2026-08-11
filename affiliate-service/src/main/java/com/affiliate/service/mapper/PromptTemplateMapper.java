package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.PromptTemplateResponse;
import com.affiliate.service.dto.response.PromptTemplateVersionResponse;
import com.affiliate.service.entity.PromptTemplate;
import com.affiliate.service.entity.PromptTemplateVersion;
import com.affiliate.service.entity.User;
import org.springframework.stereotype.Component;

@Component
public class PromptTemplateMapper {

    public PromptTemplateResponse toResponse(PromptTemplate template) {
        return new PromptTemplateResponse(
                template.getId(),
                template.getName(),
                template.getContentType(),
                template.getProviderType(),
                template.getDescription(),
                template.getCurrentVersionNumber(),
                template.isActive(),
                template.isDefaultTemplate(),
                template.getCreatedAt(),
                template.getUpdatedAt()
        );
    }

    public PromptTemplateVersionResponse toResponse(PromptTemplateVersion version) {
        User createdBy = version.getCreatedBy();

        return new PromptTemplateVersionResponse(
                version.getId(),
                version.getPromptTemplate().getId(),
                version.getVersionNumber(),
                version.getPromptText(),
                version.getChangeNotes(),
                createdBy != null ? createdBy.getId() : null,
                createdBy != null ? createdBy.getFirstName() + " " + createdBy.getLastName() : null,
                version.getCreatedAt()
        );
    }
}
