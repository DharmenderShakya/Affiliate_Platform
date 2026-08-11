package com.affiliate.service.service;

import com.affiliate.service.dto.request.ProductImageRequest;
import com.affiliate.service.dto.response.ProductImageResponse;

import java.util.List;
import java.util.UUID;

public interface ProductImageService {

    ProductImageResponse create(UUID productId, ProductImageRequest request);

    ProductImageResponse update(UUID id, ProductImageRequest request);

    void delete(UUID id);

    List<ProductImageResponse> getByProduct(UUID productId);
}
