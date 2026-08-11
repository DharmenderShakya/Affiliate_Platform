package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ComparisonSectionRequest;
import com.affiliate.service.dto.response.ComparisonSectionResponse;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonSection;
import com.affiliate.service.exception.ComparisonNotFoundException;
import com.affiliate.service.exception.ComparisonSectionNotFoundException;
import com.affiliate.service.mapper.ComparisonSectionMapper;
import com.affiliate.service.repository.ComparisonRepository;
import com.affiliate.service.repository.ComparisonSectionRepository;
import com.affiliate.service.service.ComparisonSectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ComparisonSectionServiceImpl implements ComparisonSectionService {

    private final ComparisonSectionRepository repository;
    private final ComparisonRepository comparisonRepository;
    private final ComparisonSectionMapper mapper;

    @Override
    public ComparisonSectionResponse create(UUID comparisonId, ComparisonSectionRequest request) {
        Comparison comparison = comparisonRepository.findById(comparisonId)
                .orElseThrow(() -> new ComparisonNotFoundException(comparisonId));

        ComparisonSection entity = ComparisonSection.builder()
                .comparison(comparison)
                .title(request.title().trim())
                .content(request.content())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public ComparisonSectionResponse update(UUID id, ComparisonSectionRequest request) {
        ComparisonSection entity = findOrThrow(id);
        entity.setTitle(request.title().trim());
        entity.setContent(request.content());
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
    public List<ComparisonSectionResponse> getByComparison(UUID comparisonId) {
        return repository.findByComparisonIdOrderByDisplayOrderAsc(comparisonId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private ComparisonSection findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ComparisonSectionNotFoundException(id));
    }
}
