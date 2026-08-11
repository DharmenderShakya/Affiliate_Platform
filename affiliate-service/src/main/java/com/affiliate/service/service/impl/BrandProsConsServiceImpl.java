package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BrandProsConsRequest;
import com.affiliate.service.dto.response.BrandProsConsResponse;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.BrandProsCons;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.exception.BrandProsConsNotFoundException;
import com.affiliate.service.mapper.BrandProsConsMapper;
import com.affiliate.service.repository.BrandProsConsRepository;
import com.affiliate.service.repository.BrandRepository;
import com.affiliate.service.service.BrandProsConsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BrandProsConsServiceImpl implements BrandProsConsService {

    private final BrandProsConsRepository repository;
    private final BrandRepository brandRepository;
    private final BrandProsConsMapper mapper;

    @Override
    public BrandProsConsResponse create(UUID brandId, BrandProsConsRequest request) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException(brandId));

        BrandProsCons entity = BrandProsCons.builder()
                .brand(brand)
                .type(request.type())
                .text(request.text().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public BrandProsConsResponse update(UUID id, BrandProsConsRequest request) {
        BrandProsCons entity = findOrThrow(id);
        entity.setType(request.type());
        entity.setText(request.text().trim());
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
    public List<BrandProsConsResponse> getByBrand(UUID brandId) {
        return repository.findByBrandIdOrderByDisplayOrderAsc(brandId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private BrandProsCons findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new BrandProsConsNotFoundException(id));
    }
}
