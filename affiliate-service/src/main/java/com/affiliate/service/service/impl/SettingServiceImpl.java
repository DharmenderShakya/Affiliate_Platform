package com.affiliate.service.service.impl;

import com.affiliate.service.config.CacheConfig;
import com.affiliate.service.dto.request.BulkSettingUpdateRequest;
import com.affiliate.service.dto.request.SettingGroupRequest;
import com.affiliate.service.dto.request.SettingImportItem;
import com.affiliate.service.dto.request.SettingImportRequest;
import com.affiliate.service.dto.request.SettingRequest;
import com.affiliate.service.dto.request.SettingResetRequest;
import com.affiliate.service.dto.request.SettingSearchRequest;
import com.affiliate.service.dto.request.SettingValueUpdate;
import com.affiliate.service.dto.response.BulkOperationFailure;
import com.affiliate.service.dto.response.BulkSettingUpdateResponse;
import com.affiliate.service.dto.response.SettingAuditLogResponse;
import com.affiliate.service.dto.response.SettingExportItem;
import com.affiliate.service.dto.response.SettingGroupResponse;
import com.affiliate.service.dto.response.SettingGroupWithSettingsResponse;
import com.affiliate.service.dto.response.SettingImportResponse;
import com.affiliate.service.dto.response.SettingResetResponse;
import com.affiliate.service.dto.response.SettingResponse;
import com.affiliate.service.entity.ApplicationSetting;
import com.affiliate.service.entity.SettingAuditAction;
import com.affiliate.service.entity.SettingAuditLog;
import com.affiliate.service.entity.SettingGroup;
import com.affiliate.service.entity.SettingType;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.InvalidSettingException;
import com.affiliate.service.exception.SettingAlreadyExistsException;
import com.affiliate.service.exception.SettingGroupAlreadyExistsException;
import com.affiliate.service.exception.SettingGroupNotFoundException;
import com.affiliate.service.exception.SettingNotFoundException;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.SettingAuditLogMapper;
import com.affiliate.service.mapper.SettingGroupMapper;
import com.affiliate.service.mapper.SettingMapper;
import com.affiliate.service.repository.SettingAuditLogRepository;
import com.affiliate.service.repository.SettingGroupRepository;
import com.affiliate.service.repository.SettingRepository;
import com.affiliate.service.repository.SettingSpecification;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.security.SettingEncryptionService;
import com.affiliate.service.service.SettingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SettingServiceImpl implements SettingService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final String MASKED_VALUE = "********";

    private final SettingRepository settingRepository;
    private final SettingGroupRepository settingGroupRepository;
    private final SettingAuditLogRepository settingAuditLogRepository;
    private final UserRepository userRepository;
    private final SettingMapper settingMapper;
    private final SettingGroupMapper settingGroupMapper;
    private final SettingAuditLogMapper settingAuditLogMapper;
    private final SettingEncryptionService encryptionService;
    private final CacheManager cacheManager;
    private final ObjectMapper objectMapper;

    @Override
    public SettingResponse createSetting(SettingRequest request, UUID createdByUserId) {
        if (settingRepository.existsBySettingKey(request.settingKey())) {
            throw new SettingAlreadyExistsException(request.settingKey());
        }
        SettingGroup group = findGroupOrThrow(request.settingGroupId());
        validateValueForType(request.settingType(), request.settingValue());

        boolean encrypted = Boolean.TRUE.equals(request.encrypted());
        User createdBy = createdByUserId != null ? findUserOrThrow(createdByUserId) : null;

        ApplicationSetting setting = ApplicationSetting.builder()
                .settingGroup(group)
                .settingKey(request.settingKey().trim())
                .settingLabel(request.settingLabel().trim())
                .settingValue(encrypted ? encryptionService.encrypt(request.settingValue()) : request.settingValue())
                .defaultValue(encrypted ? encryptionService.encrypt(request.defaultValue()) : request.defaultValue())
                .settingType(request.settingType())
                .required(Boolean.TRUE.equals(request.required()))
                .editable(request.editable() == null || request.editable())
                .encrypted(encrypted)
                .placeholder(request.placeholder())
                .helpText(request.helpText())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .active(request.active() == null || request.active())
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .build();

        ApplicationSetting saved = settingRepository.save(setting);
        recordAudit(saved.getSettingKey(), SettingAuditAction.CREATE, null,
                maskIfEncrypted(request.settingValue(), encrypted), createdBy);
        return settingMapper.toResponse(saved);
    }

    // settingKey is immutable once created - other code (getSettingValue
    // callers) may reference it directly, so silently letting it change here
    // would be a hidden breaking change to callers.
    @Override
    public SettingResponse updateSetting(UUID id, SettingRequest request, UUID updatedByUserId) {
        ApplicationSetting setting = findByUuidOrThrow(id);

        if (!setting.getSettingKey().equals(request.settingKey())) {
            throw new InvalidSettingException("settingKey cannot be changed after creation");
        }
        if (!setting.isEditable()) {
            throw new InvalidSettingException("Setting '" + setting.getSettingKey() + "' is not editable");
        }

        SettingGroup group = findGroupOrThrow(request.settingGroupId());
        validateValueForType(request.settingType(), request.settingValue());

        boolean wasEncrypted = setting.isEncrypted();
        String oldValue = setting.getSettingValue();
        boolean encrypted = Boolean.TRUE.equals(request.encrypted());
        User updatedBy = updatedByUserId != null ? findUserOrThrow(updatedByUserId) : null;

        setting.setSettingGroup(group);
        setting.setSettingLabel(request.settingLabel().trim());
        setting.setSettingValue(encrypted ? encryptionService.encrypt(request.settingValue()) : request.settingValue());
        setting.setDefaultValue(encrypted ? encryptionService.encrypt(request.defaultValue()) : request.defaultValue());
        setting.setSettingType(request.settingType());
        setting.setRequired(Boolean.TRUE.equals(request.required()));
        setting.setEditable(request.editable() == null || request.editable());
        setting.setEncrypted(encrypted);
        setting.setPlaceholder(request.placeholder());
        setting.setHelpText(request.helpText());
        if (request.displayOrder() != null) {
            setting.setDisplayOrder(request.displayOrder());
        }
        if (request.active() != null) {
            setting.setActive(request.active());
        }
        setting.setUpdatedBy(updatedBy);

        ApplicationSetting saved = settingRepository.save(setting);
        evictCache(saved.getSettingKey());
        recordAudit(saved.getSettingKey(), SettingAuditAction.UPDATE,
                maskIfEncrypted(oldValue, wasEncrypted),
                maskIfEncrypted(request.settingValue(), encrypted), updatedBy);
        return settingMapper.toResponse(saved);
    }

    @Override
    public void deleteSetting(UUID id, UUID deletedByUserId) {
        ApplicationSetting setting = findByUuidOrThrow(id);
        if (setting.isRequired()) {
            throw new InvalidSettingException(
                    "Setting '" + setting.getSettingKey() + "' is required and cannot be deleted");
        }
        User deletedBy = deletedByUserId != null ? findUserOrThrow(deletedByUserId) : null;

        settingRepository.delete(setting);
        evictCache(setting.getSettingKey());
        recordAudit(setting.getSettingKey(), SettingAuditAction.DELETE,
                maskIfEncrypted(setting.getSettingValue(), setting.isEncrypted()), null, deletedBy);
    }

    @Override
    @Transactional(readOnly = true)
    public SettingResponse getSetting(UUID id) {
        return settingMapper.toResponse(findByUuidOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public SettingResponse getBySettingKey(String settingKey) {
        return settingMapper.toResponse(findByKeyOrThrow(settingKey));
    }

    // The cached hot path: other services call this frequently (e.g. every
    // AI request reading ai.default_model, every upload reading
    // media.max_upload_size_mb). unless=null so a not-yet-configured setting
    // (legitimately null) isn't cached forever - it gets re-checked until an
    // admin actually sets a value, at which point it caches normally.
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.SETTINGS_CACHE, key = "#settingKey", unless = "#result == null")
    public String getSettingValue(String settingKey) {
        ApplicationSetting setting = findByKeyOrThrow(settingKey);
        String rawValue = setting.getSettingValue() != null ? setting.getSettingValue() : setting.getDefaultValue();
        if (rawValue == null) {
            return null;
        }
        return setting.isEncrypted() ? encryptionService.decrypt(rawValue) : rawValue;
    }

    @Override
    public BulkSettingUpdateResponse updateValues(BulkSettingUpdateRequest request, UUID updatedByUserId) {
        User updatedBy = updatedByUserId != null ? findUserOrThrow(updatedByUserId) : null;
        List<SettingResponse> updated = new ArrayList<>();
        List<BulkOperationFailure> failed = new ArrayList<>();

        for (SettingValueUpdate item : request.settings()) {
            try {
                ApplicationSetting setting = findByKeyOrThrow(item.settingKey());
                if (!setting.isEditable()) {
                    throw new InvalidSettingException("Setting '" + setting.getSettingKey() + "' is not editable");
                }
                validateValueForType(setting.getSettingType(), item.settingValue());

                String oldValue = setting.getSettingValue();
                setting.setSettingValue(setting.isEncrypted()
                        ? encryptionService.encrypt(item.settingValue())
                        : item.settingValue());
                setting.setUpdatedBy(updatedBy);

                ApplicationSetting saved = settingRepository.save(setting);
                evictCache(saved.getSettingKey());
                recordAudit(saved.getSettingKey(), SettingAuditAction.UPDATE,
                        maskIfEncrypted(oldValue, setting.isEncrypted()),
                        maskIfEncrypted(item.settingValue(), setting.isEncrypted()), updatedBy);
                updated.add(settingMapper.toResponse(saved));
            } catch (RuntimeException ex) {
                failed.add(new BulkOperationFailure(item.settingKey(), ex.getMessage()));
            }
        }

        return new BulkSettingUpdateResponse(updated, failed);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SettingResponse> search(SettingSearchRequest request, Pageable pageable) {
        Specification<ApplicationSetting> spec = SettingSpecification.fromCriteria(request);
        return settingRepository.findAll(spec, pageable).map(settingMapper::toResponse);
    }

    @Override
    public SettingGroupResponse createGroup(SettingGroupRequest request) {
        if (settingGroupRepository.existsByGroupName(request.groupName())) {
            throw new SettingGroupAlreadyExistsException(request.groupName());
        }
        SettingGroup group = SettingGroup.builder()
                .groupName(request.groupName().trim())
                .description(request.description())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .active(request.active() == null || request.active())
                .build();
        return settingGroupMapper.toResponse(settingGroupRepository.save(group));
    }

    @Override
    public SettingGroupResponse updateGroup(Long id, SettingGroupRequest request) {
        SettingGroup group = findGroupOrThrow(id);
        boolean nameChanged = !group.getGroupName().equals(request.groupName());
        if (nameChanged && settingGroupRepository.existsByGroupName(request.groupName())) {
            throw new SettingGroupAlreadyExistsException(request.groupName());
        }

        group.setGroupName(request.groupName().trim());
        group.setDescription(request.description());
        if (request.displayOrder() != null) {
            group.setDisplayOrder(request.displayOrder());
        }
        if (request.active() != null) {
            group.setActive(request.active());
        }
        return settingGroupMapper.toResponse(settingGroupRepository.save(group));
    }

    // Blocked while the group still has settings (the DB FK would reject
    // this anyway with an opaque constraint violation) - orphaning settings
    // from their group would break the grouped-settings UI this module
    // exists to serve.
    @Override
    public void deleteGroup(Long id) {
        SettingGroup group = findGroupOrThrow(id);
        if (settingRepository.existsBySettingGroupId(id)) {
            throw new InvalidSettingException(
                    "Cannot delete group '" + group.getGroupName() + "' while it still has settings");
        }
        settingGroupRepository.delete(group);
    }

    @Override
    @Transactional(readOnly = true)
    public SettingGroupResponse getGroup(Long id) {
        return settingGroupMapper.toResponse(findGroupOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SettingGroupResponse> getAllGroups() {
        return settingGroupRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(settingGroupMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SettingGroupWithSettingsResponse> getGroupedSettings() {
        List<SettingGroupWithSettingsResponse> result = new ArrayList<>();
        for (SettingGroup group : settingGroupRepository.findByActiveTrueOrderByDisplayOrderAsc()) {
            List<SettingResponse> settings = settingRepository
                    .findBySettingGroupIdOrderByDisplayOrderAsc(group.getId()).stream()
                    .filter(ApplicationSetting::isActive)
                    .map(settingMapper::toResponse)
                    .toList();
            result.add(new SettingGroupWithSettingsResponse(group.getUuid(), group.getGroupName(),
                    group.getDescription(), group.getDisplayOrder(), group.isActive(), settings));
        }
        return result;
    }

    // Encrypted settings are exported with a null value - an export file is
    // exactly the kind of artifact that ends up shared/committed carelessly,
    // so a decrypted secret (or even ciphertext) never leaves the system here.
    @Override
    @Transactional(readOnly = true)
    public List<SettingExportItem> exportSettings() {
        return settingRepository.findAll().stream()
                .map(setting -> new SettingExportItem(
                        setting.getSettingGroup() != null ? setting.getSettingGroup().getGroupName() : null,
                        setting.getSettingKey(),
                        setting.getSettingLabel(),
                        setting.isEncrypted() ? null : setting.getSettingValue(),
                        setting.isEncrypted() ? null : setting.getDefaultValue(),
                        setting.getSettingType(),
                        setting.isRequired(),
                        setting.isEditable(),
                        setting.isEncrypted(),
                        setting.getPlaceholder(),
                        setting.getHelpText(),
                        setting.getDisplayOrder()
                ))
                .toList();
    }

    // Upserts by settingKey (round-trippable with exportSettings); missing
    // groups are created on the fly so an export can be replayed into a
    // fresh database. Best-effort: one bad item doesn't abort the batch.
    @Override
    public SettingImportResponse importSettings(SettingImportRequest request, UUID importedByUserId) {
        User importedBy = importedByUserId != null ? findUserOrThrow(importedByUserId) : null;
        List<SettingResponse> imported = new ArrayList<>();
        List<BulkOperationFailure> failed = new ArrayList<>();

        for (SettingImportItem item : request.settings()) {
            try {
                validateValueForType(item.settingType(), item.settingValue());
                SettingGroup group = resolveOrCreateGroup(item.settingGroupName());
                boolean encrypted = Boolean.TRUE.equals(item.encrypted());

                ApplicationSetting existing = settingRepository.findBySettingKey(item.settingKey()).orElse(null);
                String oldValue = existing != null ? existing.getSettingValue() : null;
                boolean wasEncrypted = existing != null && existing.isEncrypted();

                ApplicationSetting setting = existing != null ? existing : ApplicationSetting.builder()
                        .settingKey(item.settingKey().trim())
                        .createdBy(importedBy)
                        .build();

                // exportSettings() always nulls an encrypted setting's value/defaultValue
                // (by design - never leak a secret into an export file). Re-importing that
                // same export onto a system where the setting already exists must NOT wipe
                // out its real stored value just because the import item carries null.
                boolean keepExistingValue = wasEncrypted && item.settingValue() == null;
                boolean keepExistingDefault = wasEncrypted && item.defaultValue() == null;

                setting.setSettingGroup(group);
                setting.setSettingLabel(item.settingLabel().trim());
                if (!keepExistingValue) {
                    setting.setSettingValue(encrypted ? encryptionService.encrypt(item.settingValue()) : item.settingValue());
                }
                if (!keepExistingDefault) {
                    setting.setDefaultValue(encrypted ? encryptionService.encrypt(item.defaultValue()) : item.defaultValue());
                }
                setting.setSettingType(item.settingType());
                setting.setRequired(Boolean.TRUE.equals(item.required()));
                setting.setEditable(item.editable() == null || item.editable());
                setting.setEncrypted(encrypted);
                setting.setPlaceholder(item.placeholder());
                setting.setHelpText(item.helpText());
                setting.setDisplayOrder(item.displayOrder() != null ? item.displayOrder() : 0);
                setting.setActive(true);
                setting.setUpdatedBy(importedBy);

                ApplicationSetting saved = settingRepository.save(setting);
                evictCache(saved.getSettingKey());
                recordAudit(saved.getSettingKey(), SettingAuditAction.IMPORT,
                        maskIfEncrypted(oldValue, wasEncrypted),
                        maskIfEncrypted(item.settingValue(), encrypted), importedBy);
                imported.add(settingMapper.toResponse(saved));
            } catch (RuntimeException ex) {
                failed.add(new BulkOperationFailure(item.settingKey(), ex.getMessage()));
            }
        }

        return new SettingImportResponse(imported, failed);
    }

    @Override
    public SettingResetResponse resetToDefault(SettingResetRequest request) {
        List<String> keys = request != null ? request.settingKeys() : null;
        List<SettingResponse> reset = new ArrayList<>();
        List<BulkOperationFailure> failed = new ArrayList<>();

        if (keys == null || keys.isEmpty()) {
            for (ApplicationSetting setting : settingRepository.findAll()) {
                resetOne(setting, reset);
            }
        } else {
            for (String key : keys) {
                try {
                    resetOne(findByKeyOrThrow(key), reset);
                } catch (RuntimeException ex) {
                    failed.add(new BulkOperationFailure(key, ex.getMessage()));
                }
            }
        }

        return new SettingResetResponse(reset, failed);
    }

    private void resetOne(ApplicationSetting setting, List<SettingResponse> reset) {
        String oldValue = setting.getSettingValue();
        setting.setSettingValue(setting.getDefaultValue());
        ApplicationSetting saved = settingRepository.save(setting);
        evictCache(saved.getSettingKey());
        recordAudit(saved.getSettingKey(), SettingAuditAction.RESET,
                maskIfEncrypted(oldValue, setting.isEncrypted()),
                maskIfEncrypted(setting.getDefaultValue(), setting.isEncrypted()), null);
        reset.add(settingMapper.toResponse(saved));
    }

    // Drops every cached value and re-warms straight away (rather than just
    // letting entries repopulate lazily on next read) so a post-refresh
    // caller sees consistent, fresh data immediately - matches SettingCacheWarmer's
    // own startup warm-up logic.
    @Override
    public void refreshCache() {
        Cache cache = cacheManager.getCache(CacheConfig.SETTINGS_CACHE);
        if (cache != null) {
            cache.clear();
        }
        int warmed = 0;
        for (ApplicationSetting setting : settingRepository.findByActiveTrueOrderByDisplayOrderAsc()) {
            getSettingValue(setting.getSettingKey());
            warmed++;
        }
        log.info("Settings cache refreshed: {} value(s) re-warmed", warmed);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SettingAuditLogResponse> getAuditLog(String settingKey, Pageable pageable) {
        return settingAuditLogRepository.findBySettingKeyOrderByCreatedAtDesc(settingKey, pageable)
                .map(settingAuditLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SettingAuditLogResponse> getAllAuditLogs(Pageable pageable) {
        return settingAuditLogRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(settingAuditLogMapper::toResponse);
    }

    private void recordAudit(String settingKey, SettingAuditAction action, String oldValue, String newValue,
                              User changedBy) {
        SettingAuditLog auditLog = SettingAuditLog.builder()
                .settingKey(settingKey)
                .action(action)
                .oldValue(oldValue)
                .newValue(newValue)
                .changedBy(changedBy)
                .build();
        settingAuditLogRepository.save(auditLog);
    }

    // The audit trail records that an encrypted setting changed, never what
    // it changed to/from - a fixed mask, not derived from the real value's
    // length, so the log itself never leaks anything about the secret.
    private String maskIfEncrypted(String value, boolean encrypted) {
        if (!encrypted) {
            return value;
        }
        return value != null && !value.isBlank() ? MASKED_VALUE : value;
    }

    private SettingGroup resolveOrCreateGroup(String groupName) {
        return settingGroupRepository.findByGroupName(groupName)
                .orElseGet(() -> {
                    int nextOrder = settingGroupRepository.findAllByOrderByDisplayOrderAsc().size() + 1;
                    SettingGroup newGroup = SettingGroup.builder()
                            .groupName(groupName.trim())
                            .displayOrder(nextOrder)
                            .active(true)
                            .build();
                    return settingGroupRepository.save(newGroup);
                });
    }

    // Setting Type Validation: values are always plain strings in storage
    // (see ApplicationSetting), so format is checked here against the
    // setting's declared type rather than via static bean-validation
    // annotations, which can't express "validate differently per row".
    private void validateValueForType(SettingType type, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        switch (type) {
            case NUMBER -> {
                try {
                    Double.parseDouble(value);
                } catch (NumberFormatException ex) {
                    throw new InvalidSettingException("Value '" + value + "' is not a valid number");
                }
            }
            case BOOLEAN -> {
                if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
                    throw new InvalidSettingException("Value '" + value + "' is not a valid boolean (expected true/false)");
                }
            }
            case EMAIL -> {
                if (!EMAIL_PATTERN.matcher(value).matches()) {
                    throw new InvalidSettingException("Value '" + value + "' is not a valid email address");
                }
            }
            case URL -> {
                boolean valid;
                try {
                    URI uri = new URI(value);
                    valid = uri.getScheme() != null
                            && (uri.getScheme().equalsIgnoreCase("http") || uri.getScheme().equalsIgnoreCase("https"));
                } catch (URISyntaxException ex) {
                    valid = false;
                }
                if (!valid) {
                    throw new InvalidSettingException("Value '" + value + "' is not a valid http(s) URL");
                }
            }
            case JSON -> {
                try {
                    objectMapper.readTree(value);
                } catch (Exception ex) {
                    throw new InvalidSettingException("Value is not valid JSON: " + ex.getMessage());
                }
            }
            case TEXT, PASSWORD -> {
                // No format constraint beyond being a string.
            }
        }
    }

    private void evictCache(String settingKey) {
        Cache cache = cacheManager.getCache(CacheConfig.SETTINGS_CACHE);
        if (cache != null) {
            cache.evict(settingKey);
        }
    }

    private SettingGroup findGroupOrThrow(Long id) {
        return settingGroupRepository.findById(id)
                .orElseThrow(() -> new SettingGroupNotFoundException(id));
    }

    private ApplicationSetting findByUuidOrThrow(UUID id) {
        return settingRepository.findByUuid(id)
                .orElseThrow(() -> new SettingNotFoundException(id));
    }

    private ApplicationSetting findByKeyOrThrow(String settingKey) {
        return settingRepository.findBySettingKey(settingKey)
                .orElseThrow(() -> new SettingNotFoundException(settingKey));
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
