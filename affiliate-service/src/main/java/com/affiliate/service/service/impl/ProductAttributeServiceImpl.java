package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductAttributeRequest;
import com.affiliate.service.dto.response.ProductAttributeResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.ProductAttribute;
import com.affiliate.service.exception.ProductAttributeNotFoundException;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.mapper.ProductAttributeMapper;
import com.affiliate.service.repository.ProductAttributeRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.ProductAttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductAttributeServiceImpl implements ProductAttributeService {

    private final ProductAttributeRepository attributeRepository;
    private final ProductRepository productRepository;
    private final ProductAttributeMapper attributeMapper;

    @Override
    public ProductAttributeResponse create(UUID productId, ProductAttributeRequest request) {
        Product product = findProductOrThrow(productId);

        ProductAttribute attribute = ProductAttribute.builder()
                .product(product)
                .name(request.name().trim())
                .value(request.value().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return attributeMapper.toResponse(attributeRepository.save(attribute));
    }

    @Override
    public ProductAttributeResponse update(UUID id, ProductAttributeRequest request) {
        ProductAttribute attribute = findAttributeOrThrow(id);

        attribute.setName(request.name().trim());
        attribute.setValue(request.value().trim());
        if (request.displayOrder() != null) {
            attribute.setDisplayOrder(request.displayOrder());
        }

        return attributeMapper.toResponse(attributeRepository.save(attribute));
    }

    @Override
    public void delete(UUID id) {
        attributeRepository.delete(findAttributeOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductAttributeResponse> getByProduct(UUID productId) {
        return attributeRepository.findByProductIdOrderByDisplayOrderAsc(productId).stream()
                .map(attributeMapper::toResponse)
                .toList();
    }

    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private ProductAttribute findAttributeOrThrow(UUID id) {
        return attributeRepository.findById(id)
                .orElseThrow(() -> new ProductAttributeNotFoundException(id));
    }
}
