package com.affiliate.service.service;

import com.affiliate.service.dto.request.CategoryPageSectionRequest;
import com.affiliate.service.dto.response.CategoryPageSectionResponse;

import java.util.List;
import java.util.UUID;

public interface CategoryPageSectionService {

    CategoryPageSectionResponse create(UUID categoryId, CategoryPageSectionRequest request);

    CategoryPageSectionResponse update(UUID id, CategoryPageSectionRequest request);

    void delete(UUID id);

    /** Admin view - every section (active and hidden), in display order. */
    List<CategoryPageSectionResponse> getByCategory(UUID categoryId);
}
