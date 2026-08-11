package com.affiliate.service.service;

import com.affiliate.service.dto.request.ProductFaqRequest;
import com.affiliate.service.dto.response.ProductFaqResponse;

import java.util.List;
import java.util.UUID;

public interface ProductFaqService {

    ProductFaqResponse create(UUID productId, ProductFaqRequest request);

    ProductFaqResponse update(UUID id, ProductFaqRequest request);

    void delete(UUID id);

    List<ProductFaqResponse> getByProduct(UUID productId);
}
