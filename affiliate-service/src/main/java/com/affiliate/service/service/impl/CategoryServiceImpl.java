package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.CategoryRequest;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.entity.Category;
import com.affiliate.service.exception.CategoryAlreadyExistsException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.exception.InvalidCategoryHierarchyException;
import com.affiliate.service.mapper.CategoryMapper;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.service.CategoryService;
import com.affiliate.service.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public CategoryResponse create(CategoryRequest request) {
        Category parent = resolveParent(request.parentId());
        String slug = resolveSlugForCreate(request);

        Category category = Category.builder()
                .name(request.name().trim())
                .slug(slug)
                .description(request.description())
                .imageUrl(request.imageUrl())
                .parent(parent)
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .active(request.active() != null ? request.active() : true)
                .build();

        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    public CategoryResponse update(UUID id, CategoryRequest request) {
        Category category = findCategoryOrThrow(id);

        if (request.parentId() != null) {
            if (request.parentId().equals(id)) {
                throw new InvalidCategoryHierarchyException("A category cannot be its own parent");
            }
            Category newParent = resolveParent(request.parentId());
            validateNoCycle(category, newParent);
            category.setParent(newParent);
        } else {
            category.setParent(null);
        }

        category.setSlug(resolveSlugForUpdate(category, request));
        category.setName(request.name().trim());
        category.setDescription(request.description());
        category.setImageUrl(request.imageUrl());

        if (request.displayOrder() != null) {
            category.setDisplayOrder(request.displayOrder());
        }
        if (request.active() != null) {
            category.setActive(request.active());
        }

        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    public void delete(UUID id) {
        categoryRepository.delete(findCategoryOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(UUID id) {
        return categoryMapper.toResponse(findCategoryOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new CategoryNotFoundException(slug));
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getTree() {
        List<Category> all = categoryRepository.findAllByOrderByDisplayOrderAsc();

        Map<UUID, List<Category>> childrenByParentId = all.stream()
                .filter(category -> category.getParent() != null)
                .collect(Collectors.groupingBy(category -> category.getParent().getId()));

        return all.stream()
                .filter(category -> category.getParent() == null)
                .map(category -> buildNode(category, childrenByParentId))
                .toList();
    }

    private CategoryResponse buildNode(Category category, Map<UUID, List<Category>> childrenByParentId) {
        List<CategoryResponse> children = childrenByParentId
                .getOrDefault(category.getId(), List.of())
                .stream()
                .map(child -> buildNode(child, childrenByParentId))
                .toList();

        return categoryMapper.toResponse(category, children);
    }

    private Category findCategoryOrThrow(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private Category resolveParent(UUID parentId) {
        if (parentId == null) {
            return null;
        }
        return categoryRepository.findById(parentId)
                .orElseThrow(() -> new CategoryNotFoundException(parentId));
    }

    // A cycle exists if walking up from the proposed new parent ever reaches
    // the category being updated (covers both direct self-parenting and
    // deeper descendant-as-parent cases).
    private void validateNoCycle(Category category, Category newParent) {
        Category current = newParent;
        while (current != null) {
            if (current.getId().equals(category.getId())) {
                throw new InvalidCategoryHierarchyException("A category cannot be a descendant of itself");
            }
            current = current.getParent();
        }
    }

    private String resolveSlugForCreate(CategoryRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.name() : request.slug());

        if (autoGenerate) {
            return generateUniqueSlug(base, null);
        }

        if (categoryRepository.existsBySlug(base)) {
            throw new CategoryAlreadyExistsException(base);
        }
        return base;
    }

    private String resolveSlugForUpdate(Category category, CategoryRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.name() : request.slug());

        if (base.equals(category.getSlug())) {
            return base;
        }

        if (autoGenerate) {
            return generateUniqueSlug(base, category.getId());
        }

        if (categoryRepository.existsBySlug(base)) {
            throw new CategoryAlreadyExistsException(base);
        }
        return base;
    }

    // Auto-generated slugs silently resolve collisions with a numeric suffix;
    // an explicitly-supplied slug that collides fails loudly instead (see
    // resolveSlugForCreate/Update), since that's an intentional user choice.
    private String generateUniqueSlug(String base, UUID excludingId) {
        String candidate = base;
        int suffix = 2;
        while (isSlugTaken(candidate, excludingId)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private boolean isSlugTaken(String slug, UUID excludingId) {
        return categoryRepository.findBySlug(slug)
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .isPresent();
    }
}
