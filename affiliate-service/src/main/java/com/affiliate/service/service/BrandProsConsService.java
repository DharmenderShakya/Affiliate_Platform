package com.affiliate.service.service;

import com.affiliate.service.dto.request.BrandProsConsRequest;
import com.affiliate.service.dto.response.BrandProsConsResponse;

import java.util.List;
import java.util.UUID;

public interface BrandProsConsService {

    BrandProsConsResponse create(UUID brandId, BrandProsConsRequest request);

    BrandProsConsResponse update(UUID id, BrandProsConsRequest request);

    void delete(UUID id);

    List<BrandProsConsResponse> getByBrand(UUID brandId);
}
