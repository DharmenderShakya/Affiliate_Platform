package com.affiliate.service.service;

import com.affiliate.service.dto.request.BannerRequest;
import com.affiliate.service.dto.response.BannerResponse;

import java.util.List;
import java.util.UUID;

public interface BannerService {

    BannerResponse create(BannerRequest request);

    BannerResponse update(UUID id, BannerRequest request);

    void delete(UUID id);

    BannerResponse getById(UUID id);

    List<BannerResponse> getAll();

    List<BannerResponse> getActive();
}
