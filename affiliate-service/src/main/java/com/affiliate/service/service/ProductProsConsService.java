package com.affiliate.service.service;

import com.affiliate.service.dto.request.ProductProsConsRequest;
import com.affiliate.service.dto.response.ProductProsConsResponse;

import java.util.List;
import java.util.UUID;

public interface ProductProsConsService {

    ProductProsConsResponse create(UUID productId, ProductProsConsRequest request);

    ProductProsConsResponse update(UUID id, ProductProsConsRequest request);

    void delete(UUID id);

    List<ProductProsConsResponse> getByProduct(UUID productId);
}
