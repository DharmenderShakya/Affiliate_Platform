package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductRatingBreakdownRequest;
import com.affiliate.service.dto.response.ProductRatingBreakdownResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.ProductRatingBreakdown;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.exception.ProductRatingBreakdownNotFoundException;
import com.affiliate.service.mapper.ProductRatingBreakdownMapper;
import com.affiliate.service.repository.ProductRatingBreakdownRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.ProductRatingBreakdownService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductRatingBreakdownServiceImpl implements ProductRatingBreakdownService {

    private final ProductRatingBreakdownRepository repository;
    private final ProductRepository productRepository;
    private final ProductRatingBreakdownMapper mapper;

    @Override
    public ProductRatingBreakdownResponse create(UUID productId, ProductRatingBreakdownRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        ProductRatingBreakdown entity = ProductRatingBreakdown.builder()
                .product(product)
                .category(request.category().trim())
                .score(request.score())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public ProductRatingBreakdownResponse update(UUID id, ProductRatingBreakdownRequest request) {
        ProductRatingBreakdown entity = findOrThrow(id);
        entity.setCategory(request.category().trim());
        entity.setScore(request.score());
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
    public List<ProductRatingBreakdownResponse> getByProduct(UUID productId) {
        return repository.findByProductIdOrderByDisplayOrderAsc(productId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private ProductRatingBreakdown findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ProductRatingBreakdownNotFoundException(id));
    }
}
