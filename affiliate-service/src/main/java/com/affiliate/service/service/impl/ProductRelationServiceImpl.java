package com.affiliate.service.service.impl;

import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.exception.InvalidProductRelationException;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.mapper.ProductMapper;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.ProductRelationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductRelationServiceImpl implements ProductRelationService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public List<ProductResponse> addRelatedProduct(UUID productId, UUID relatedProductId) {
        Product product = findProductOrThrow(productId);
        product.addRelatedProduct(resolveCounterpart(productId, relatedProductId));
        productRepository.save(product);
        return toSortedResponses(product.getRelatedProducts());
    }

    @Override
    public List<ProductResponse> removeRelatedProduct(UUID productId, UUID relatedProductId) {
        Product product = findProductOrThrow(productId);
        product.removeRelatedProduct(findProductOrThrow(relatedProductId));
        productRepository.save(product);
        return toSortedResponses(product.getRelatedProducts());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getRelatedProducts(UUID productId) {
        return toSortedResponses(findProductOrThrow(productId).getRelatedProducts());
    }

    @Override
    public List<ProductResponse> addCrossSellProduct(UUID productId, UUID crossSellProductId) {
        Product product = findProductOrThrow(productId);
        product.addCrossSellProduct(resolveCounterpart(productId, crossSellProductId));
        productRepository.save(product);
        return toSortedResponses(product.getCrossSellProducts());
    }

    @Override
    public List<ProductResponse> removeCrossSellProduct(UUID productId, UUID crossSellProductId) {
        Product product = findProductOrThrow(productId);
        product.removeCrossSellProduct(findProductOrThrow(crossSellProductId));
        productRepository.save(product);
        return toSortedResponses(product.getCrossSellProducts());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getCrossSellProducts(UUID productId) {
        return toSortedResponses(findProductOrThrow(productId).getCrossSellProducts());
    }

    @Override
    public List<ProductResponse> addUpSellProduct(UUID productId, UUID upSellProductId) {
        Product product = findProductOrThrow(productId);
        product.addUpSellProduct(resolveCounterpart(productId, upSellProductId));
        productRepository.save(product);
        return toSortedResponses(product.getUpSellProducts());
    }

    @Override
    public List<ProductResponse> removeUpSellProduct(UUID productId, UUID upSellProductId) {
        Product product = findProductOrThrow(productId);
        product.removeUpSellProduct(findProductOrThrow(upSellProductId));
        productRepository.save(product);
        return toSortedResponses(product.getUpSellProducts());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getUpSellProducts(UUID productId) {
        return toSortedResponses(findProductOrThrow(productId).getUpSellProducts());
    }

    // Resolves the counterpart product for a new association, rejecting a
    // product being linked to itself.
    private Product resolveCounterpart(UUID productId, UUID counterpartId) {
        if (productId.equals(counterpartId)) {
            throw new InvalidProductRelationException("A product cannot be related to itself");
        }
        return findProductOrThrow(counterpartId);
    }

    private List<ProductResponse> toSortedResponses(Set<Product> products) {
        return products.stream()
                .map(productMapper::toResponse)
                .sorted(Comparator.comparing(ProductResponse::name))
                .toList();
    }

    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
