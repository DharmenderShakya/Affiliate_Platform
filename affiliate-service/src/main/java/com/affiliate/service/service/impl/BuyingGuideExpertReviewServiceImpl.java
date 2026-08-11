package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BuyingGuideExpertReviewRequest;
import com.affiliate.service.dto.response.BuyingGuideExpertReviewResponse;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideExpertReview;
import com.affiliate.service.exception.BuyingGuideNotFoundException;
import com.affiliate.service.mapper.BuyingGuideExpertReviewMapper;
import com.affiliate.service.repository.BuyingGuideExpertReviewRepository;
import com.affiliate.service.repository.BuyingGuideRepository;
import com.affiliate.service.service.BuyingGuideExpertReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BuyingGuideExpertReviewServiceImpl implements BuyingGuideExpertReviewService {

    private final BuyingGuideExpertReviewRepository repository;
    private final BuyingGuideRepository buyingGuideRepository;
    private final BuyingGuideExpertReviewMapper mapper;

    @Override
    public BuyingGuideExpertReviewResponse upsert(UUID guideId, BuyingGuideExpertReviewRequest request) {
        BuyingGuideExpertReview entity = repository.findByBuyingGuideId(guideId).orElseGet(() -> {
            BuyingGuide guide = buyingGuideRepository.findById(guideId)
                    .orElseThrow(() -> new BuyingGuideNotFoundException(guideId));
            return BuyingGuideExpertReview.builder().buyingGuide(guide).build();
        });

        entity.setOverview(request.overview());
        entity.setPerformance(request.performance());
        entity.setComfort(request.comfort());
        entity.setDurability(request.durability());
        entity.setValue(request.value());
        entity.setWhoShouldBuy(request.whoShouldBuy());
        entity.setWhoShouldAvoid(request.whoShouldAvoid());
        entity.setFinalVerdict(request.finalVerdict());

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(UUID guideId) {
        repository.findByBuyingGuideId(guideId).ifPresent(repository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BuyingGuideExpertReviewResponse> getByGuide(UUID guideId) {
        return repository.findByBuyingGuideId(guideId).map(mapper::toResponse);
    }
}
