package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ComparisonFaqRequest;
import com.affiliate.service.dto.response.ComparisonFaqResponse;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonFaq;
import com.affiliate.service.exception.ComparisonFaqNotFoundException;
import com.affiliate.service.exception.ComparisonNotFoundException;
import com.affiliate.service.mapper.ComparisonFaqMapper;
import com.affiliate.service.repository.ComparisonFaqRepository;
import com.affiliate.service.repository.ComparisonRepository;
import com.affiliate.service.service.ComparisonFaqService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ComparisonFaqServiceImpl implements ComparisonFaqService {

    private final ComparisonFaqRepository repository;
    private final ComparisonRepository comparisonRepository;
    private final ComparisonFaqMapper mapper;

    @Override
    public ComparisonFaqResponse create(UUID comparisonId, ComparisonFaqRequest request) {
        Comparison comparison = comparisonRepository.findById(comparisonId)
                .orElseThrow(() -> new ComparisonNotFoundException(comparisonId));

        ComparisonFaq entity = ComparisonFaq.builder()
                .comparison(comparison)
                .question(request.question().trim())
                .answer(request.answer().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public ComparisonFaqResponse update(UUID id, ComparisonFaqRequest request) {
        ComparisonFaq entity = findOrThrow(id);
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
    public List<ComparisonFaqResponse> getByComparison(UUID comparisonId) {
        return repository.findByComparisonIdOrderByDisplayOrderAsc(comparisonId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private ComparisonFaq findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ComparisonFaqNotFoundException(id));
    }
}
