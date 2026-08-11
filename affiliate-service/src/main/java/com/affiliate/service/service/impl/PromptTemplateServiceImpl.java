package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.PromptPreviewRequest;
import com.affiliate.service.dto.request.PromptTemplateRequest;
import com.affiliate.service.dto.request.PromptTemplateUpdateRequest;
import com.affiliate.service.dto.request.PromptTemplateVersionRequest;
import com.affiliate.service.dto.response.PromptPreviewResponse;
import com.affiliate.service.dto.response.PromptTemplateResponse;
import com.affiliate.service.dto.response.PromptTemplateVersionResponse;
import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiProviderType;
import com.affiliate.service.entity.PromptTemplate;
import com.affiliate.service.entity.PromptTemplateVersion;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.PromptTemplateAlreadyExistsException;
import com.affiliate.service.exception.PromptTemplateNotFoundException;
import com.affiliate.service.exception.PromptTemplateVersionNotFoundException;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.PromptTemplateMapper;
import com.affiliate.service.repository.PromptTemplateRepository;
import com.affiliate.service.repository.PromptTemplateVersionRepository;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.service.PromptTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
public class PromptTemplateServiceImpl implements PromptTemplateService {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{(\\w+)}}");

    private final PromptTemplateRepository promptTemplateRepository;
    private final PromptTemplateVersionRepository promptTemplateVersionRepository;
    private final UserRepository userRepository;
    private final PromptTemplateMapper promptTemplateMapper;

    @Override
    public PromptTemplateResponse create(PromptTemplateRequest request, UUID createdByUserId) {
        if (promptTemplateRepository.existsByName(request.name())) {
            throw new PromptTemplateAlreadyExistsException(request.name());
        }

        boolean makeDefault = Boolean.TRUE.equals(request.defaultTemplate());
        if (makeDefault) {
            clearExistingDefault(request.contentType(), request.providerType());
        }

        PromptTemplate template = PromptTemplate.builder()
                .name(request.name().trim())
                .contentType(request.contentType())
                .providerType(request.providerType())
                .description(request.description())
                .currentVersionNumber(1)
                .active(request.active() != null ? request.active() : true)
                .defaultTemplate(makeDefault)
                .build();
        template = promptTemplateRepository.save(template);

        PromptTemplateVersion version = PromptTemplateVersion.builder()
                .promptTemplate(template)
                .versionNumber(1)
                .promptText(request.promptText())
                .changeNotes("Initial version")
                .createdBy(resolveUser(createdByUserId))
                .build();
        promptTemplateVersionRepository.save(version);

        return promptTemplateMapper.toResponse(template);
    }

    @Override
    public PromptTemplateResponse update(UUID id, PromptTemplateUpdateRequest request) {
        PromptTemplate template = findTemplateOrThrow(id);

        if (!template.getName().equalsIgnoreCase(request.name()) && promptTemplateRepository.existsByName(request.name())) {
            throw new PromptTemplateAlreadyExistsException(request.name());
        }

        boolean makeDefault = Boolean.TRUE.equals(request.defaultTemplate());
        if (makeDefault && !template.isDefaultTemplate()) {
            clearExistingDefault(request.contentType(), request.providerType());
        }

        template.setName(request.name().trim());
        template.setContentType(request.contentType());
        template.setProviderType(request.providerType());
        template.setDescription(request.description());
        template.setDefaultTemplate(makeDefault);
        if (request.active() != null) {
            template.setActive(request.active());
        }

        return promptTemplateMapper.toResponse(promptTemplateRepository.save(template));
    }

    @Override
    public void delete(UUID id) {
        promptTemplateRepository.delete(findTemplateOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PromptTemplateResponse getById(UUID id) {
        return promptTemplateMapper.toResponse(findTemplateOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromptTemplateResponse> getAll() {
        return promptTemplateRepository.findAll().stream()
                .map(promptTemplateMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromptTemplateResponse> getByContentType(AiContentType contentType) {
        return promptTemplateRepository.findByContentTypeOrderByNameAsc(contentType).stream()
                .map(promptTemplateMapper::toResponse)
                .toList();
    }

    @Override
    public PromptTemplateResponse activate(UUID id) {
        PromptTemplate template = findTemplateOrThrow(id);
        template.setActive(true);
        return promptTemplateMapper.toResponse(promptTemplateRepository.save(template));
    }

    @Override
    public PromptTemplateResponse deactivate(UUID id) {
        PromptTemplate template = findTemplateOrThrow(id);
        template.setActive(false);
        return promptTemplateMapper.toResponse(promptTemplateRepository.save(template));
    }

    @Override
    public PromptTemplateVersionResponse createVersion(UUID templateId, PromptTemplateVersionRequest request,
                                                         UUID createdByUserId) {
        PromptTemplate template = findTemplateOrThrow(templateId);
        int nextVersionNumber = template.getCurrentVersionNumber() + 1;

        PromptTemplateVersion version = PromptTemplateVersion.builder()
                .promptTemplate(template)
                .versionNumber(nextVersionNumber)
                .promptText(request.promptText())
                .changeNotes(request.changeNotes())
                .createdBy(resolveUser(createdByUserId))
                .build();
        version = promptTemplateVersionRepository.save(version);

        template.setCurrentVersionNumber(nextVersionNumber);
        promptTemplateRepository.save(template);

        return promptTemplateMapper.toResponse(version);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromptTemplateVersionResponse> getVersions(UUID templateId) {
        findTemplateOrThrow(templateId);
        return promptTemplateVersionRepository.findByPromptTemplateIdOrderByVersionNumberDesc(templateId).stream()
                .map(promptTemplateMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PromptTemplateVersionResponse getVersion(UUID templateId, int versionNumber) {
        return promptTemplateMapper.toResponse(findVersionOrThrow(templateId, versionNumber));
    }

    // Pure render - no AI provider is called. Unresolved {{placeholders}} are
    // left as-is so the caller can see what's still missing.
    @Override
    @Transactional(readOnly = true)
    public PromptPreviewResponse preview(UUID templateId, PromptPreviewRequest request) {
        PromptTemplate template = findTemplateOrThrow(templateId);
        PromptTemplateVersion currentVersion = findVersionOrThrow(templateId, template.getCurrentVersionNumber());

        String rendered = renderTemplate(currentVersion.getPromptText(), request.variables());

        return new PromptPreviewResponse(rendered, currentVersion.getVersionNumber());
    }

    private String renderTemplate(String promptText, Map<String, String> variables) {
        if (variables == null || variables.isEmpty()) {
            return promptText;
        }

        Matcher matcher = VARIABLE_PATTERN.matcher(promptText);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String variableName = matcher.group(1);
            String replacement = variables.getOrDefault(variableName, matcher.group());
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    // Only one default template per (contentType, providerType) pair; a null
    // providerType means "generic" and is scoped separately from any specific vendor.
    private void clearExistingDefault(AiContentType contentType, AiProviderType providerType) {
        (providerType != null
                ? promptTemplateRepository.findByContentTypeAndProviderTypeAndDefaultTemplateTrue(contentType, providerType)
                : promptTemplateRepository.findByContentTypeAndProviderTypeIsNullAndDefaultTemplateTrue(contentType)
        ).ifPresent(existingDefault -> {
            existingDefault.setDefaultTemplate(false);
            promptTemplateRepository.save(existingDefault);
        });
    }

    private PromptTemplate findTemplateOrThrow(UUID id) {
        return promptTemplateRepository.findById(id)
                .orElseThrow(() -> new PromptTemplateNotFoundException(id));
    }

    private PromptTemplateVersion findVersionOrThrow(UUID templateId, int versionNumber) {
        return promptTemplateVersionRepository.findByPromptTemplateIdAndVersionNumber(templateId, versionNumber)
                .orElseThrow(() -> new PromptTemplateVersionNotFoundException(templateId, versionNumber));
    }

    private User resolveUser(UUID userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
