package com.affiliate.service.service;

import com.affiliate.service.dto.request.ProductRatingBreakdownRequest;
import com.affiliate.service.dto.response.ProductRatingBreakdownResponse;

import java.util.List;
import java.util.UUID;

public interface ProductRatingBreakdownService {

    ProductRatingBreakdownResponse create(UUID productId, ProductRatingBreakdownRequest request);

    ProductRatingBreakdownResponse update(UUID id, ProductRatingBreakdownRequest request);

    void delete(UUID id);

    List<ProductRatingBreakdownResponse> getByProduct(UUID productId);
}
