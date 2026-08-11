package com.affiliate.service.service;

import com.affiliate.service.dto.request.BulkSettingUpdateRequest;
import com.affiliate.service.dto.request.SettingGroupRequest;
import com.affiliate.service.dto.request.SettingImportRequest;
import com.affiliate.service.dto.request.SettingRequest;
import com.affiliate.service.dto.request.SettingResetRequest;
import com.affiliate.service.dto.request.SettingSearchRequest;
import com.affiliate.service.dto.response.BulkSettingUpdateResponse;
import com.affiliate.service.dto.response.SettingExportItem;
import com.affiliate.service.dto.response.SettingGroupResponse;
import com.affiliate.service.dto.response.SettingGroupWithSettingsResponse;
import com.affiliate.service.dto.response.SettingAuditLogResponse;
import com.affiliate.service.dto.response.SettingImportResponse;
import com.affiliate.service.dto.response.SettingResetResponse;
import com.affiliate.service.dto.response.SettingResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface SettingService {

    SettingResponse createSetting(SettingRequest request, UUID createdByUserId);

    SettingResponse updateSetting(UUID id, SettingRequest request, UUID updatedByUserId);

    void deleteSetting(UUID id, UUID deletedByUserId);

    SettingResponse getSetting(UUID id);

    SettingResponse getBySettingKey(String settingKey);

    /**
     * The resolved, decrypted effective value (settingValue, falling back to
     * defaultValue) for internal use by other services/components - never
     * exposed directly over the API (see SettingMapper's masking for that).
     * Backed by a Spring Cache (see CacheConfig.SETTINGS_CACHE) since this is
     * the frequently-read hot path a settings module exists to serve cheaply.
     */
    String getSettingValue(String settingKey);

    /** Bulk value-only update (PUT /settings semantics) - best-effort, partial success. */
    BulkSettingUpdateResponse updateValues(BulkSettingUpdateRequest request, UUID updatedByUserId);

    Page<SettingResponse> search(SettingSearchRequest request, Pageable pageable);

    SettingGroupResponse createGroup(SettingGroupRequest request);

    SettingGroupResponse updateGroup(Long id, SettingGroupRequest request);

    void deleteGroup(Long id);

    SettingGroupResponse getGroup(Long id);

    List<SettingGroupResponse> getAllGroups();

    /** Every active group with its active settings nested - the shape a settings screen renders. */
    List<SettingGroupWithSettingsResponse> getGroupedSettings();

    /** Encrypted settings are exported with a null value - never a decrypted secret in plaintext. */
    List<SettingExportItem> exportSettings();

    /** Upserts by settingKey; unknown groups are created on the fly. Best-effort, partial success. */
    SettingImportResponse importSettings(SettingImportRequest request, UUID importedByUserId);

    /** Resets specific keys, or every setting if none are given. Best-effort, partial success. */
    SettingResetResponse resetToDefault(SettingResetRequest request);

    /** Clears every cached value and immediately re-warms it from the database. */
    void refreshCache();

    Page<SettingAuditLogResponse> getAuditLog(String settingKey, Pageable pageable);

    Page<SettingAuditLogResponse> getAllAuditLogs(Pageable pageable);
}
