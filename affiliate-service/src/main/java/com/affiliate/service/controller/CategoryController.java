package com.affiliate.service.controller;

import com.affiliate.service.dto.request.CategoryFaqRequest;
import com.affiliate.service.dto.request.CategoryRequest;
import com.affiliate.service.dto.response.CategoryFaqResponse;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.service.CategoryFaqService;
import com.affiliate.service.service.CategoryService;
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
@RequestMapping("/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "CMS category management, including hierarchical (parent/child) organization")
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryFaqService categoryFaqService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a category",
            description = "Creates a new category. If slug is omitted, it is generated from the name and made unique automatically.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Category created"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid parent hierarchy"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Parent category not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a category",
            description = "Replaces a category's details. Re-parenting is validated to prevent circular hierarchies.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid parent hierarchy"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Category or parent category not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<CategoryResponse> update(@Parameter(description = "Category id") @PathVariable UUID id,
                                                     @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a category",
            description = "Deletes a category. Any child categories are orphaned (moved to top level), not deleted.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Category deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Category id") @PathVariable UUID id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a category by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    public ResponseEntity<CategoryResponse> getById(@Parameter(description = "Category id") @PathVariable UUID id) {
        return ResponseEntity.ok(categoryService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List all categories",
            description = "Returns a flat list of all categories ordered by display order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categories returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<CategoryResponse>> getAll() {
        return ResponseEntity.ok(categoryService.getAll());
    }

    @GetMapping("/tree")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get the category tree",
            description = "Returns top-level categories with their descendants nested under 'children'.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category tree returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<CategoryResponse>> getTree() {
        return ResponseEntity.ok(categoryService.getTree());
    }

    // ===== FAQs =====

    @PostMapping("/{categoryId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a FAQ to a category")
    public ResponseEntity<CategoryFaqResponse> addFaq(
            @PathVariable UUID categoryId, @Valid @RequestBody CategoryFaqRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryFaqService.create(categoryId, request));
    }

    @PutMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a category FAQ")
    public ResponseEntity<CategoryFaqResponse> updateFaq(
            @PathVariable UUID id, @Valid @RequestBody CategoryFaqRequest request) {
        return ResponseEntity.ok(categoryFaqService.update(id, request));
    }

    @DeleteMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a category FAQ")
    public ResponseEntity<Void> deleteFaq(@PathVariable UUID id) {
        categoryFaqService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{categoryId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a category's FAQs")
    public ResponseEntity<List<CategoryFaqResponse>> getFaqs(@PathVariable UUID categoryId) {
        return ResponseEntity.ok(categoryFaqService.getByCategory(categoryId));
    }
}
