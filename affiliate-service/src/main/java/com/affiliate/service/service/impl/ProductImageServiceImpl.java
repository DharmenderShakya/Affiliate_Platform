package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductImageRequest;
import com.affiliate.service.dto.response.ProductImageResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.ProductImage;
import com.affiliate.service.exception.InvalidImageUrlException;
import com.affiliate.service.exception.ProductImageNotFoundException;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.mapper.ProductImageMapper;
import com.affiliate.service.repository.ProductImageRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.ProductImageService;
import com.affiliate.service.util.ImageUrlValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductImageServiceImpl implements ProductImageService {

    private final ProductImageRepository productImageRepository;
    private final ProductRepository productRepository;
    private final ProductImageMapper productImageMapper;

    @Override
    public ProductImageResponse create(UUID productId, ProductImageRequest request) {
        Product product = findProductOrThrow(productId);
        validateImageUrl(request.imageUrl());

        boolean primary = Boolean.TRUE.equals(request.primary());
        if (primary) {
            clearExistingPrimary(productId);
        }

        ProductImage image = ProductImage.builder()
                .product(product)
                .imageUrl(request.imageUrl())
                .altText(request.altText())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .primary(primary)
                .build();

        return productImageMapper.toResponse(productImageRepository.save(image));
    }

    @Override
    public ProductImageResponse update(UUID id, ProductImageRequest request) {
        ProductImage image = findImageOrThrow(id);
        validateImageUrl(request.imageUrl());

        boolean primary = Boolean.TRUE.equals(request.primary());
        if (primary && !image.isPrimary()) {
            clearExistingPrimary(image.getProduct().getId());
        }

        image.setImageUrl(request.imageUrl());
        image.setAltText(request.altText());
        if (request.displayOrder() != null) {
            image.setDisplayOrder(request.displayOrder());
        }
        image.setPrimary(primary);

        return productImageMapper.toResponse(productImageRepository.save(image));
    }

    @Override
    public void delete(UUID id) {
        productImageRepository.delete(findImageOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductImageResponse> getByProduct(UUID productId) {
        return productImageRepository.findByProductIdOrderByDisplayOrderAsc(productId).stream()
                .map(productImageMapper::toResponse)
                .toList();
    }

    // Only one image per product may be primary (the cover image); assigning
    // a new primary demotes whichever image previously held that flag.
    private void clearExistingPrimary(UUID productId) {
        productImageRepository.findByProductIdAndPrimaryTrue(productId)
                .ifPresent(existingPrimary -> {
                    existingPrimary.setPrimary(false);
                    productImageRepository.save(existingPrimary);
                });
    }

    private void validateImageUrl(String url) {
        if (!ImageUrlValidator.isImageUrl(url)) {
            throw new InvalidImageUrlException("imageUrl must point to an image file");
        }
    }

    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private ProductImage findImageOrThrow(UUID id) {
        return productImageRepository.findById(id)
                .orElseThrow(() -> new ProductImageNotFoundException(id));
    }
}
