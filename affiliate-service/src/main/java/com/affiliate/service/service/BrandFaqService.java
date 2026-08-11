package com.affiliate.service.service;

import com.affiliate.service.dto.request.BrandFaqRequest;
import com.affiliate.service.dto.response.BrandFaqResponse;

import java.util.List;
import java.util.UUID;

public interface BrandFaqService {

    BrandFaqResponse create(UUID brandId, BrandFaqRequest request);

    BrandFaqResponse update(UUID id, BrandFaqRequest request);

    void delete(UUID id);

    List<BrandFaqResponse> getByBrand(UUID brandId);
}
