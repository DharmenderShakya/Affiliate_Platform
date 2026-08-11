package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductExpertReviewRequest;
import com.affiliate.service.dto.response.ProductExpertReviewResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.ProductExpertReview;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.mapper.ProductExpertReviewMapper;
import com.affiliate.service.repository.ProductExpertReviewRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.ProductExpertReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductExpertReviewServiceImpl implements ProductExpertReviewService {

    private final ProductExpertReviewRepository repository;
    private final ProductRepository productRepository;
    private final ProductExpertReviewMapper mapper;

    @Override
    public ProductExpertReviewResponse upsert(UUID productId, ProductExpertReviewRequest request) {
        ProductExpertReview entity = repository.findByProductId(productId).orElseGet(() -> {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException(productId));
            return ProductExpertReview.builder().product(product).build();
        });

        entity.setOverview(request.overview());
        entity.setPerformance(request.performance());
        entity.setComfort(request.comfort());
        entity.setDesign(request.design());
        entity.setBuildQuality(request.buildQuality());
        entity.setWhoShouldBuy(request.whoShouldBuy());
        entity.setWhoShouldAvoid(request.whoShouldAvoid());
        entity.setFinalVerdict(request.finalVerdict());

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(UUID productId) {
        repository.findByProductId(productId).ifPresent(repository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductExpertReviewResponse> getByProduct(UUID productId) {
        return repository.findByProductId(productId).map(mapper::toResponse);
    }
}
