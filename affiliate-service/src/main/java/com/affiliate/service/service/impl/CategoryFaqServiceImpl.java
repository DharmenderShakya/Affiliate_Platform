package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.CategoryFaqRequest;
import com.affiliate.service.dto.response.CategoryFaqResponse;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.CategoryFaq;
import com.affiliate.service.exception.CategoryFaqNotFoundException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.mapper.CategoryFaqMapper;
import com.affiliate.service.repository.CategoryFaqRepository;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.service.CategoryFaqService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryFaqServiceImpl implements CategoryFaqService {

    private final CategoryFaqRepository repository;
    private final CategoryRepository categoryRepository;
    private final CategoryFaqMapper mapper;

    @Override
    public CategoryFaqResponse create(UUID categoryId, CategoryFaqRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        CategoryFaq entity = CategoryFaq.builder()
                .category(category)
                .question(request.question().trim())
                .answer(request.answer().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public CategoryFaqResponse update(UUID id, CategoryFaqRequest request) {
        CategoryFaq entity = findOrThrow(id);
        entity.setQuestion(request.question().trim());
        entity.setAnswer(request.answer().trim());
        if (request.displayOrder() != null) {
            entity.setDisplayOrder(request.displayOrder());
        }
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        repository.delete(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryFaqResponse> getByCategory(UUID categoryId) {
        return repository.findByCategoryIdOrderByDisplayOrderAsc(categoryId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private CategoryFaq findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new CategoryFaqNotFoundException(id));
    }
}
