package com.affiliate.service.controller;

import com.affiliate.service.dto.request.PromptPreviewRequest;
import com.affiliate.service.dto.request.PromptTemplateRequest;
import com.affiliate.service.dto.request.PromptTemplateUpdateRequest;
import com.affiliate.service.dto.request.PromptTemplateVersionRequest;
import com.affiliate.service.dto.response.PromptPreviewResponse;
import com.affiliate.service.dto.response.PromptTemplateResponse;
import com.affiliate.service.dto.response.PromptTemplateVersionResponse;
import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.security.UserPrincipal;
import com.affiliate.service.service.PromptTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/prompt-templates")
@RequiredArgsConstructor
@Tag(name = "Prompt Templates", description = "Reusable, versioned prompt templates for AI content generation")
public class PromptTemplateController {

    private final PromptTemplateService promptTemplateService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a prompt template",
            description = "Creates a template and its initial version (version 1).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Template created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "409", description = "Name already in use")
    })
    public ResponseEntity<PromptTemplateResponse> create(@Valid @RequestBody PromptTemplateRequest request,
                                                           @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(promptTemplateService.create(request, principal.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a prompt template's metadata",
            description = "Updates name/contentType/providerType/description/active/default. Does not change "
                    + "prompt text - use POST /prompt-templates/{id}/versions for that.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Template updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Template not found"),
            @ApiResponse(responseCode = "409", description = "Name already in use")
    })
    public ResponseEntity<PromptTemplateResponse> update(@Parameter(description = "Template id") @PathVariable UUID id,
                                                           @Valid @RequestBody PromptTemplateUpdateRequest request) {
        return ResponseEntity.ok(promptTemplateService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a prompt template", description = "Deletes the template and all of its versions.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Template deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Template not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Template id") @PathVariable UUID id) {
        promptTemplateService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a prompt template by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Template found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Template not found")
    })
    public ResponseEntity<PromptTemplateResponse> getById(@Parameter(description = "Template id") @PathVariable UUID id) {
        return ResponseEntity.ok(promptTemplateService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List prompt templates",
            description = "Returns all templates, or only those for a given content type if contentType is supplied.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Templates returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<PromptTemplateResponse>> getAll(
            @Parameter(description = "Filter by content type") @RequestParam(required = false) AiContentType contentType) {
        return ResponseEntity.ok(contentType != null
                ? promptTemplateService.getByContentType(contentType)
                : promptTemplateService.getAll());
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Activate a prompt template")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Template activated"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Template not found")
    })
    public ResponseEntity<PromptTemplateResponse> activate(@Parameter(description = "Template id") @PathVariable UUID id) {
        return ResponseEntity.ok(promptTemplateService.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Deactivate a prompt template")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Template deactivated"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Template not found")
    })
    public ResponseEntity<PromptTemplateResponse> deactivate(@Parameter(description = "Template id") @PathVariable UUID id) {
        return ResponseEntity.ok(promptTemplateService.deactivate(id));
    }

    @PostMapping("/{id}/versions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a new template version",
            description = "Appends a new version with updated prompt text and bumps the template's current version.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Version created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Template not found")
    })
    public ResponseEntity<PromptTemplateVersionResponse> createVersion(
            @Parameter(description = "Template id") @PathVariable UUID id,
            @Valid @RequestBody PromptTemplateVersionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(promptTemplateService.createVersion(id, request, principal.getId()));
    }

    @GetMapping("/{id}/versions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a template's versions", description = "Most recent version first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Versions returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Template not found")
    })
    public ResponseEntity<List<PromptTemplateVersionResponse>> getVersions(
            @Parameter(description = "Template id") @PathVariable UUID id) {
        return ResponseEntity.ok(promptTemplateService.getVersions(id));
    }

    @GetMapping("/{id}/versions/{versionNumber}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a specific template version")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Version found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Template or version not found")
    })
    public ResponseEntity<PromptTemplateVersionResponse> getVersion(
            @Parameter(description = "Template id") @PathVariable UUID id,
            @Parameter(description = "Version number") @PathVariable int versionNumber) {
        return ResponseEntity.ok(promptTemplateService.getVersion(id, versionNumber));
    }

    @PostMapping("/{id}/preview")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Preview a rendered prompt",
            description = "Renders the template's current version with the given variables substituted in. Does "
                    + "not call any AI provider - this is a dry run.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preview rendered"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Template not found")
    })
    public ResponseEntity<PromptPreviewResponse> preview(@Parameter(description = "Template id") @PathVariable UUID id,
                                                           @RequestBody PromptPreviewRequest request) {
        return ResponseEntity.ok(promptTemplateService.preview(id, request));
    }
}
