package com.affiliate.service.service;

import com.affiliate.service.dto.request.ProductAttributeRequest;
import com.affiliate.service.dto.response.ProductAttributeResponse;

import java.util.List;
import java.util.UUID;

public interface ProductAttributeService {

    ProductAttributeResponse create(UUID productId, ProductAttributeRequest request);

    ProductAttributeResponse update(UUID id, ProductAttributeRequest request);

    void delete(UUID id);

    List<ProductAttributeResponse> getByProduct(UUID productId);
}
