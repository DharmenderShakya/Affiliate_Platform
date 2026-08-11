package com.affiliate.service.controller;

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
import com.affiliate.service.dto.response.SettingImportResponse;
import com.affiliate.service.dto.response.SettingResetResponse;
import com.affiliate.service.dto.response.SettingResponse;
import com.affiliate.service.entity.SettingType;
import com.affiliate.service.security.UserPrincipal;
import com.affiliate.service.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/settings")
@RequiredArgsConstructor
@Tag(name = "Settings", description = "Application Settings: the central, database-backed, cached configuration "
        + "system for the CMS (general/company/email/auth/jwt/ai/media/seo/... settings). Sensitive values "
        + "(is_encrypted=true) are always masked in responses; the decrypted value is only ever available "
        + "in-process to other services, never over this API.")
public class SettingController {

    private final SettingService settingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Create a setting",
            description = "Defines a new setting under an existing group. If encrypted is true, settingValue/"
                    + "defaultValue are encrypted at rest and always masked in responses thereafter.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Setting created"),
            @ApiResponse(responseCode = "400", description = "Validation failed, or settingValue doesn't match settingType's format"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "settingGroupId not found"),
            @ApiResponse(responseCode = "409", description = "settingKey already in use")
    })
    public ResponseEntity<SettingResponse> createSetting(@Valid @RequestBody SettingRequest request,
                                                          @AuthenticationPrincipal UserPrincipal principal) {
        SettingResponse response = settingService.createSetting(request, principal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Update a setting's full definition",
            description = "Replaces label/value/type/validation/UI fields. settingKey is immutable - the request's "
                    + "settingKey must match the existing one. Rejected if the setting isn't editable. For just "
                    + "changing values in bulk, use PUT /settings instead.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Setting updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed, settingKey was changed, value doesn't match settingType, or the setting isn't editable"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Setting or settingGroupId not found")
    })
    public ResponseEntity<SettingResponse> updateSetting(@Parameter(description = "Setting id") @PathVariable UUID id,
                                                          @Valid @RequestBody SettingRequest request,
                                                          @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(settingService.updateSetting(id, request, principal.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Delete a setting", description = "Rejected for settings flagged required=true - reset it "
            + "to its default instead of removing it entirely.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Setting deleted"),
            @ApiResponse(responseCode = "400", description = "Setting is required and cannot be deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Setting not found")
    })
    public ResponseEntity<Void> deleteSetting(@Parameter(description = "Setting id") @PathVariable UUID id,
                                               @AuthenticationPrincipal UserPrincipal principal) {
        settingService.deleteSetting(id, principal.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/id/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER', 'USER')")
    @Operation(summary = "Get a setting by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Setting found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Setting not found")
    })
    public ResponseEntity<SettingResponse> getSetting(@Parameter(description = "Setting id") @PathVariable UUID id) {
        return ResponseEntity.ok(settingService.getSetting(id));
    }

    @GetMapping("/{key}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER', 'USER')")
    @Operation(summary = "Get a setting by key",
            description = "settingValue is masked (\"********\") when the setting is encrypted; the real value is "
                    + "never returned over this API.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Setting found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Setting not found")
    })
    public ResponseEntity<SettingResponse> getBySettingKey(@Parameter(description = "Setting key, e.g. 'email.smtp_host'") @PathVariable String key) {
        return ResponseEntity.ok(settingService.getBySettingKey(key));
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Bulk-update setting values",
            description = "The common \"save settings page\" action: updates just the value of each listed "
                    + "settingKey, leaving every other field (label/type/etc.) untouched. Best-effort - an unknown "
                    + "key, a non-editable setting, or a value that doesn't match its settingType is reported as a "
                    + "failure without aborting the rest of the batch.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Batch processed (see failed[] for any per-item errors)"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<BulkSettingUpdateResponse> updateValues(@Valid @RequestBody BulkSettingUpdateRequest request,
                                                                    @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(settingService.updateValues(request, principal.getId()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER', 'USER')")
    @Operation(summary = "Search/list settings",
            description = "Paginated, filterable listing. All filters are optional and combine; keyword matches "
                    + "settingKey/settingLabel.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Settings returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<SettingResponse>> search(
            @Parameter(description = "Free-text keyword matched against settingKey/settingLabel") @RequestParam(required = false) String keyword,
            @Parameter(description = "Filter by setting group id") @RequestParam(required = false) Long settingGroupId,
            @Parameter(description = "Filter by value type") @RequestParam(required = false) SettingType settingType,
            @Parameter(description = "Filter by active state") @RequestParam(required = false) Boolean active,
            @Parameter(description = "Filter by required state") @RequestParam(required = false) Boolean required,
            @Parameter(description = "Filter by encrypted state") @RequestParam(required = false) Boolean encrypted,
            @PageableDefault(size = 20, sort = "displayOrder") Pageable pageable) {
        SettingSearchRequest criteria = new SettingSearchRequest(
                keyword, settingGroupId, settingType, active, required, encrypted);
        return ResponseEntity.ok(settingService.search(criteria, pageable));
    }

    @PostMapping("/groups")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Create a setting group")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Group created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "409", description = "groupName already in use")
    })
    public ResponseEntity<SettingGroupResponse> createGroup(@Valid @RequestBody SettingGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(settingService.createGroup(request));
    }

    @PutMapping("/groups/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Update a setting group")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Group updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Group not found"),
            @ApiResponse(responseCode = "409", description = "groupName already in use")
    })
    public ResponseEntity<SettingGroupResponse> updateGroup(@Parameter(description = "Setting group id") @PathVariable Long id,
                                                             @Valid @RequestBody SettingGroupRequest request) {
        return ResponseEntity.ok(settingService.updateGroup(id, request));
    }

    @DeleteMapping("/groups/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Delete a setting group", description = "Rejected while the group still has settings.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Group deleted"),
            @ApiResponse(responseCode = "400", description = "Group still has settings"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Group not found")
    })
    public ResponseEntity<Void> deleteGroup(@Parameter(description = "Setting group id") @PathVariable Long id) {
        settingService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/groups/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER', 'USER')")
    @Operation(summary = "Get a setting group by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Group found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Group not found")
    })
    public ResponseEntity<SettingGroupResponse> getGroup(@Parameter(description = "Setting group id") @PathVariable Long id) {
        return ResponseEntity.ok(settingService.getGroup(id));
    }

    @GetMapping("/groups")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER', 'USER')")
    @Operation(summary = "List all setting groups", description = "Flat list, ordered by displayOrder. For groups "
            + "with their settings nested, use GET /settings/grouped instead.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Groups returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<SettingGroupResponse>> getAllGroups() {
        return ResponseEntity.ok(settingService.getAllGroups());
    }

    @GetMapping("/grouped")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER', 'USER')")
    @Operation(summary = "Get every active group with its active settings nested",
            description = "The shape a settings-management screen renders directly: one section per group.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grouped settings returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<SettingGroupWithSettingsResponse>> getGroupedSettings() {
        return ResponseEntity.ok(settingService.getGroupedSettings());
    }

    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER', 'USER')")
    @Operation(summary = "Export every setting",
            description = "Portable representation (groups referenced by name, not id) suitable for re-importing "
                    + "via POST /settings/import - into this instance or a fresh one. Encrypted settings are "
                    + "exported with a null value; their real value never leaves the system this way.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Settings exported"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<SettingExportItem>> exportSettings() {
        return ResponseEntity.ok(settingService.exportSettings());
    }

    @PostMapping("/import")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Import settings",
            description = "Upserts by settingKey (matches GET /settings/export's shape); a referenced group that "
                    + "doesn't exist yet is created automatically. Best-effort - one bad item is reported as a "
                    + "failure without aborting the rest of the batch.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Batch processed (see failed[] for any per-item errors)"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<SettingImportResponse> importSettings(@Valid @RequestBody SettingImportRequest request,
                                                                  @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(settingService.importSettings(request, principal.getId()));
    }

    @PostMapping("/reset")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Reset settings to their default value",
            description = "Resets only the listed settingKeys, or every setting if none are given (omit the body, "
                    + "or send an empty/null settingKeys list). Best-effort - an unknown key is reported as a "
                    + "failure without aborting the rest of the batch.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Batch processed (see failed[] for any per-item errors)"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<SettingResetResponse> resetToDefault(
            @RequestBody(required = false) SettingResetRequest request) {
        return ResponseEntity.ok(settingService.resetToDefault(request));
    }
}
