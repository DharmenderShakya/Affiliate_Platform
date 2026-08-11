package com.affiliate.service.service;

import com.affiliate.service.dto.request.CategoryRequest;
import com.affiliate.service.dto.response.CategoryResponse;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(UUID id, CategoryRequest request);

    void delete(UUID id);

    CategoryResponse getById(UUID id);

    CategoryResponse getBySlug(String slug);

    List<CategoryResponse> getAll();

    List<CategoryResponse> getTree();
}
