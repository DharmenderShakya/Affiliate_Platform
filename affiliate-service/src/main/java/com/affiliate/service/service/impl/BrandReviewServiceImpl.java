package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BrandReviewRequest;
import com.affiliate.service.dto.response.BrandReviewResponse;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.BrandReview;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.exception.BrandReviewNotFoundException;
import com.affiliate.service.mapper.BrandReviewMapper;
import com.affiliate.service.repository.BrandRepository;
import com.affiliate.service.repository.BrandReviewRepository;
import com.affiliate.service.service.BrandReviewService;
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
public class BrandReviewServiceImpl implements BrandReviewService {

    private final BrandReviewRepository repository;
    private final BrandRepository brandRepository;
    private final BrandReviewMapper mapper;

    @Override
    public BrandReviewResponse create(UUID brandId, BrandReviewRequest request) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException(brandId));

        BrandReview entity = BrandReview.builder()
                .brand(brand)
                .reviewerName(request.reviewerName().trim())
                .rating(request.rating())
                .title(request.title())
                .body(request.body().trim())
                .active(request.active() != null ? request.active() : true)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public BrandReviewResponse update(UUID id, BrandReviewRequest request) {
        BrandReview entity = findOrThrow(id);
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
    public List<BrandReviewResponse> getAllByBrand(UUID brandId) {
        return repository.findByBrandIdOrderByCreatedAtDesc(brandId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BrandReviewResponse> getActiveByBrand(UUID brandId, Pageable pageable) {
        return repository.findByBrandIdAndActiveTrue(brandId, pageable).map(mapper::toResponse);
    }

    private BrandReview findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new BrandReviewNotFoundException(id));
    }
}
