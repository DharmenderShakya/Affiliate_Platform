package com.affiliate.service.service;

import com.affiliate.service.dto.request.ProductRequest;
import com.affiliate.service.dto.request.ProductSearchRequest;
import com.affiliate.service.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ProductService {

    ProductResponse create(ProductRequest request);

    ProductResponse update(UUID id, ProductRequest request);

    void delete(UUID id);

    ProductResponse getById(UUID id);

    ProductResponse getBySlug(String slug);

    Page<ProductResponse> search(ProductSearchRequest criteria, Pageable pageable);

    Page<ProductResponse> getFeaturedProducts(Pageable pageable);

    Page<ProductResponse> getLatestProducts(Pageable pageable);

    ProductResponse publish(UUID id);

    ProductResponse unpublish(UUID id);

    ProductResponse activate(UUID id);

    ProductResponse deactivate(UUID id);
}
