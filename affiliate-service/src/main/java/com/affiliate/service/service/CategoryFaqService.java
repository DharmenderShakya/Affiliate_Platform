package com.affiliate.service.service;

import com.affiliate.service.dto.request.CategoryFaqRequest;
import com.affiliate.service.dto.response.CategoryFaqResponse;

import java.util.List;
import java.util.UUID;

public interface CategoryFaqService {

    CategoryFaqResponse create(UUID categoryId, CategoryFaqRequest request);

    CategoryFaqResponse update(UUID id, CategoryFaqRequest request);

    void delete(UUID id);

    List<CategoryFaqResponse> getByCategory(UUID categoryId);
}
