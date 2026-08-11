package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductSpecificationRequest;
import com.affiliate.service.dto.response.ProductSpecificationResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.ProductSpecification;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.exception.ProductSpecificationNotFoundException;
import com.affiliate.service.mapper.ProductSpecificationMapper;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.repository.ProductSpecificationRepository;
import com.affiliate.service.service.ProductSpecificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductSpecificationServiceImpl implements ProductSpecificationService {

    private final ProductSpecificationRepository specificationRepository;
    private final ProductRepository productRepository;
    private final ProductSpecificationMapper specificationMapper;

    @Override
    public ProductSpecificationResponse create(UUID productId, ProductSpecificationRequest request) {
        Product product = findProductOrThrow(productId);

        ProductSpecification specification = ProductSpecification.builder()
                .product(product)
                .name(request.name().trim())
                .value(request.value().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return specificationMapper.toResponse(specificationRepository.save(specification));
    }

    @Override
    public ProductSpecificationResponse update(UUID id, ProductSpecificationRequest request) {
        ProductSpecification specification = findSpecificationOrThrow(id);

        specification.setName(request.name().trim());
        specification.setValue(request.value().trim());
        if (request.displayOrder() != null) {
            specification.setDisplayOrder(request.displayOrder());
        }

        return specificationMapper.toResponse(specificationRepository.save(specification));
    }

    @Override
    public void delete(UUID id) {
        specificationRepository.delete(findSpecificationOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSpecificationResponse> getByProduct(UUID productId) {
        return specificationRepository.findByProductIdOrderByDisplayOrderAsc(productId).stream()
                .map(specificationMapper::toResponse)
                .toList();
    }

    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private ProductSpecification findSpecificationOrThrow(UUID id) {
        return specificationRepository.findById(id)
                .orElseThrow(() -> new ProductSpecificationNotFoundException(id));
    }
}
