package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductReviewRequest;
import com.affiliate.service.dto.response.ProductReviewResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.ProductReview;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.exception.ProductReviewNotFoundException;
import com.affiliate.service.mapper.ProductReviewMapper;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.repository.ProductReviewRepository;
import com.affiliate.service.service.ProductReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductReviewServiceImpl implements ProductReviewService {

    private final ProductReviewRepository repository;
    private final ProductRepository productRepository;
    private final ProductReviewMapper mapper;

    @Override
    public ProductReviewResponse create(UUID productId, ProductReviewRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        ProductReview entity = ProductReview.builder()
                .product(product)
                .reviewerName(request.reviewerName().trim())
                .rating(request.rating())
                .title(request.title())
                .body(request.body().trim())
                .active(request.active() != null ? request.active() : true)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public ProductReviewResponse update(UUID id, ProductReviewRequest request) {
        ProductReview entity = findOrThrow(id);
        entity.setReviewerName(request.reviewerName().trim());
        entity.setRating(request.rating());
        entity.setTitle(request.title());
        entity.setBody(request.body().trim());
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
    public List<ProductReviewResponse> getAllByProduct(UUID productId) {
        return repository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductReviewResponse> getActiveByProduct(UUID productId, Pageable pageable) {
        return repository.findByProductIdAndActiveTrue(productId, pageable).map(mapper::toResponse);
    }

    private ProductReview findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ProductReviewNotFoundException(id));
    }
}
