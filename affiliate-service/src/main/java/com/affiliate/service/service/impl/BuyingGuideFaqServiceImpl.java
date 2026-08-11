package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BuyingGuideFaqRequest;
import com.affiliate.service.dto.response.BuyingGuideFaqResponse;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideFaq;
import com.affiliate.service.exception.BuyingGuideFaqNotFoundException;
import com.affiliate.service.exception.BuyingGuideNotFoundException;
import com.affiliate.service.mapper.BuyingGuideFaqMapper;
import com.affiliate.service.repository.BuyingGuideFaqRepository;
import com.affiliate.service.repository.BuyingGuideRepository;
import com.affiliate.service.service.BuyingGuideFaqService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BuyingGuideFaqServiceImpl implements BuyingGuideFaqService {

    private final BuyingGuideFaqRepository repository;
    private final BuyingGuideRepository buyingGuideRepository;
    private final BuyingGuideFaqMapper mapper;

    @Override
    public BuyingGuideFaqResponse create(UUID guideId, BuyingGuideFaqRequest request) {
        BuyingGuide guide = buyingGuideRepository.findById(guideId)
                .orElseThrow(() -> new BuyingGuideNotFoundException(guideId));

        BuyingGuideFaq entity = BuyingGuideFaq.builder()
                .buyingGuide(guide)
                .question(request.question().trim())
                .answer(request.answer().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public BuyingGuideFaqResponse update(UUID id, BuyingGuideFaqRequest request) {
        BuyingGuideFaq entity = findOrThrow(id);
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
    public List<BuyingGuideFaqResponse> getByGuide(UUID guideId) {
        return repository.findByBuyingGuideIdOrderByDisplayOrderAsc(guideId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private BuyingGuideFaq findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new BuyingGuideFaqNotFoundException(id));
    }
}
