package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.CategoryPageSectionRequest;
import com.affiliate.service.dto.response.CategoryPageSectionResponse;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.CategoryPageSection;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.exception.CategoryPageSectionNotFoundException;
import com.affiliate.service.mapper.CategoryPageSectionMapper;
import com.affiliate.service.repository.CategoryPageSectionRepository;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.service.CategoryPageSectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryPageSectionServiceImpl implements CategoryPageSectionService {

    private final CategoryPageSectionRepository repository;
    private final CategoryRepository categoryRepository;
    private final CategoryPageSectionMapper mapper;

    @Override
    public CategoryPageSectionResponse create(UUID categoryId, CategoryPageSectionRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        CategoryPageSection entity = CategoryPageSection.builder()
                .category(category)
                .sectionType(request.sectionType())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .title(request.title())
                .subtitle(request.subtitle())
                .imageUrl(request.imageUrl())
                .ctaText(request.ctaText())
                .ctaLink(request.ctaLink())
                .content(request.content())
                .itemLimit(request.itemLimit())
                .active(request.active() != null ? request.active() : true)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public CategoryPageSectionResponse update(UUID id, CategoryPageSectionRequest request) {
        CategoryPageSection entity = findOrThrow(id);

        entity.setSectionType(request.sectionType());
        entity.setTitle(request.title());
        entity.setSubtitle(request.subtitle());
        entity.setImageUrl(request.imageUrl());
        entity.setCtaText(request.ctaText());
        entity.setCtaLink(request.ctaLink());
        entity.setContent(request.content());
        entity.setItemLimit(request.itemLimit());

        if (request.displayOrder() != null) {
            entity.setDisplayOrder(request.displayOrder());
        }
        if (request.active() != null) {
            entity.setActive(request.active());
        }

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        repository.delete(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryPageSectionResponse> getByCategory(UUID categoryId) {
        return repository.findByCategoryIdOrderByDisplayOrderAsc(categoryId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private CategoryPageSection findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new CategoryPageSectionNotFoundException(id));
    }
}
