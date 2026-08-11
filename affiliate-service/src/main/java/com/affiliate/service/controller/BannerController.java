package com.affiliate.service.controller;

import com.affiliate.service.dto.request.BannerRequest;
import com.affiliate.service.dto.response.BannerResponse;
import com.affiliate.service.service.BannerService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/banners")
@RequiredArgsConstructor
@Tag(name = "Banners", description = "CMS management of storefront home page hero slides")
public class BannerController {

    private final BannerService bannerService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a banner")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Banner created"),
            @ApiResponse(responseCode = "400", description = "Validation failed or imageUrl is not a valid image URL"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<BannerResponse> create(@Valid @RequestBody BannerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bannerService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a banner")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Banner updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed or imageUrl is not a valid image URL"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Banner not found")
    })
    public ResponseEntity<BannerResponse> update(@Parameter(description = "Banner id") @PathVariable UUID id,
                                                   @Valid @RequestBody BannerRequest request) {
        return ResponseEntity.ok(bannerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a banner")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Banner deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Banner not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Banner id") @PathVariable UUID id) {
        bannerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a banner by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Banner found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Banner not found")
    })
    public ResponseEntity<BannerResponse> getById(@Parameter(description = "Banner id") @PathVariable UUID id) {
        return ResponseEntity.ok(bannerService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List all banners", description = "Returns every banner (active and inactive) ordered by display order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Banners returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<BannerResponse>> getAll() {
        return ResponseEntity.ok(bannerService.getAll());
    }
}
