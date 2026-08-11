package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.entity.Category;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return toResponse(category, List.of());
    }

    public CategoryResponse toResponse(Category category, List<CategoryResponse> children) {
        Category parent = category.getParent();

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getImageUrl(),
                parent != null ? parent.getId() : null,
                parent != null ? parent.getName() : null,
                category.getDisplayOrder(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt(),
                children
        );
    }
}
