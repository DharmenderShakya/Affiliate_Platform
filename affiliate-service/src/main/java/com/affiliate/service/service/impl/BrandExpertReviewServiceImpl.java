package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BrandExpertReviewRequest;
import com.affiliate.service.dto.response.BrandExpertReviewResponse;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.BrandExpertReview;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.mapper.BrandExpertReviewMapper;
import com.affiliate.service.repository.BrandExpertReviewRepository;
import com.affiliate.service.repository.BrandRepository;
import com.affiliate.service.service.BrandExpertReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BrandExpertReviewServiceImpl implements BrandExpertReviewService {

    private final BrandExpertReviewRepository repository;
    private final BrandRepository brandRepository;
    private final BrandExpertReviewMapper mapper;

    @Override
    public BrandExpertReviewResponse upsert(UUID brandId, BrandExpertReviewRequest request) {
        BrandExpertReview entity = repository.findByBrandId(brandId).orElseGet(() -> {
            Brand brand = brandRepository.findById(brandId)
                    .orElseThrow(() -> new BrandNotFoundException(brandId));
            return BrandExpertReview.builder().brand(brand).build();
        });

        entity.setOverview(request.overview());
        entity.setProductQuality(request.productQuality());
        entity.setCustomerService(request.customerService());
        entity.setReputation(request.reputation());
        entity.setValueForMoney(request.valueForMoney());
        entity.setWhoShouldBuy(request.whoShouldBuy());
        entity.setWhoShouldAvoid(request.whoShouldAvoid());
        entity.setFinalVerdict(request.finalVerdict());

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(UUID brandId) {
        repository.findByBrandId(brandId).ifPresent(repository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BrandExpertReviewResponse> getByBrand(UUID brandId) {
        return repository.findByBrandId(brandId).map(mapper::toResponse);
    }
}
