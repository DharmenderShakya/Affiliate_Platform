package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BrandFaqRequest;
import com.affiliate.service.dto.response.BrandFaqResponse;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.BrandFaq;
import com.affiliate.service.exception.BrandFaqNotFoundException;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.mapper.BrandFaqMapper;
import com.affiliate.service.repository.BrandFaqRepository;
import com.affiliate.service.repository.BrandRepository;
import com.affiliate.service.service.BrandFaqService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BrandFaqServiceImpl implements BrandFaqService {

    private final BrandFaqRepository repository;
    private final BrandRepository brandRepository;
    private final BrandFaqMapper mapper;

    @Override
    public BrandFaqResponse create(UUID brandId, BrandFaqRequest request) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException(brandId));

        BrandFaq entity = BrandFaq.builder()
                .brand(brand)
                .question(request.question().trim())
                .answer(request.answer().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public BrandFaqResponse update(UUID id, BrandFaqRequest request) {
        BrandFaq entity = findOrThrow(id);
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
    public List<BrandFaqResponse> getByBrand(UUID brandId) {
        return repository.findByBrandIdOrderByDisplayOrderAsc(brandId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private BrandFaq findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new BrandFaqNotFoundException(id));
    }
}
