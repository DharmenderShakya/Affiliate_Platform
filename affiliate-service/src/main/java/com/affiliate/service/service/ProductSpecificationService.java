package com.affiliate.service.service;

import com.affiliate.service.dto.request.ProductSpecificationRequest;
import com.affiliate.service.dto.response.ProductSpecificationResponse;

import java.util.List;
import java.util.UUID;

public interface ProductSpecificationService {

    ProductSpecificationResponse create(UUID productId, ProductSpecificationRequest request);

    ProductSpecificationResponse update(UUID id, ProductSpecificationRequest request);

    void delete(UUID id);

    List<ProductSpecificationResponse> getByProduct(UUID productId);
}
