package com.affiliate.service.controller;

import com.affiliate.service.dto.request.CategoryPageSectionRequest;
import com.affiliate.service.dto.response.CategoryPageResponse;
import com.affiliate.service.dto.response.CategoryPageSectionResponse;
import com.affiliate.service.service.CategoryPageSectionService;
import com.affiliate.service.service.CategoryPageService;
import io.swagger.v3.oas.annotations.Operation;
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

/**
 * Category Page Builder. The public read endpoint (/slug/{slug}) is the
 * single source of truth the frontend's dynamic category page renders
 * against - see CategoryPageServiceImpl. Everything else here is admin CRUD
 * over the section rows a category's page is built from; it must stay
 * behind auth even though it shares the /category-pages prefix with the
 * public endpoint (see SecurityConfig's PUBLIC_ENDPOINTS, which allowlists
 * only /category-pages/slug/**).
 */
@RestController
@RequestMapping("/category-pages")
@RequiredArgsConstructor
@Tag(name = "Category Page Builder", description = "Public dynamic category page resolution + admin section management")
public class CategoryPageController {

    private final CategoryPageService categoryPageService;
    private final CategoryPageSectionService sectionService;

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get the dynamically-composed category page",
            description = "Resolves every configured section's data (or a default layout if none are configured "
                    + "yet) for the given category slug. Render components according to each section's sectionType.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category page returned"),
            @ApiResponse(responseCode = "404", description = "Category not found or not active")
    })
    public ResponseEntity<CategoryPageResponse> getPage(@PathVariable String slug) {
        return ResponseEntity.ok(categoryPageService.getPage(slug));
    }

    @PostMapping("/{categoryId}/sections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a page-builder section to a category")
    public ResponseEntity<CategoryPageSectionResponse> addSection(
            @PathVariable UUID categoryId, @Valid @RequestBody CategoryPageSectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sectionService.create(categoryId, request));
    }

    @PutMapping("/sections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a page-builder section")
    public ResponseEntity<CategoryPageSectionResponse> updateSection(
            @PathVariable UUID id, @Valid @RequestBody CategoryPageSectionRequest request) {
        return ResponseEntity.ok(sectionService.update(id, request));
    }

    @DeleteMapping("/sections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a page-builder section")
    public ResponseEntity<Void> deleteSection(@PathVariable UUID id) {
        sectionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{categoryId}/sections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a category's configured sections (admin)",
            description = "Raw, unresolved section rows in display order, including inactive ones.")
    public ResponseEntity<List<CategoryPageSectionResponse>> getSections(@PathVariable UUID categoryId) {
        return ResponseEntity.ok(sectionService.getByCategory(categoryId));
    }
}
