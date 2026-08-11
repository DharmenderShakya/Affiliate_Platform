package com.affiliate.service.service;

import com.affiliate.service.dto.request.PromptPreviewRequest;
import com.affiliate.service.dto.request.PromptTemplateRequest;
import com.affiliate.service.dto.request.PromptTemplateUpdateRequest;
import com.affiliate.service.dto.request.PromptTemplateVersionRequest;
import com.affiliate.service.dto.response.PromptPreviewResponse;
import com.affiliate.service.dto.response.PromptTemplateResponse;
import com.affiliate.service.dto.response.PromptTemplateVersionResponse;
import com.affiliate.service.entity.AiContentType;

import java.util.List;
import java.util.UUID;

public interface PromptTemplateService {

    PromptTemplateResponse create(PromptTemplateRequest request, UUID createdByUserId);

    PromptTemplateResponse update(UUID id, PromptTemplateUpdateRequest request);

    void delete(UUID id);

    PromptTemplateResponse getById(UUID id);

    List<PromptTemplateResponse> getAll();

    List<PromptTemplateResponse> getByContentType(AiContentType contentType);

    PromptTemplateResponse activate(UUID id);

    PromptTemplateResponse deactivate(UUID id);

    PromptTemplateVersionResponse createVersion(UUID templateId, PromptTemplateVersionRequest request, UUID createdByUserId);

    List<PromptTemplateVersionResponse> getVersions(UUID templateId);

    PromptTemplateVersionResponse getVersion(UUID templateId, int versionNumber);

    PromptPreviewResponse preview(UUID templateId, PromptPreviewRequest request);
}
