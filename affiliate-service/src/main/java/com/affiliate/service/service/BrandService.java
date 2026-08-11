package com.affiliate.service.service;

import com.affiliate.service.dto.request.BrandRequest;
import com.affiliate.service.dto.response.BrandResponse;

import java.util.List;
import java.util.UUID;

public interface BrandService {

    BrandResponse create(BrandRequest request);

    BrandResponse update(UUID id, BrandRequest request);

    void delete(UUID id);

    BrandResponse getById(UUID id);

    BrandResponse getBySlug(String slug);

    List<BrandResponse> getAll();
}
