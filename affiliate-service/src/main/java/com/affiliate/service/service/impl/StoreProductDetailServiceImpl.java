package com.affiliate.service.service.impl;

import com.affiliate.service.dto.response.ProductFaqResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.ProductReviewResponse;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.dto.response.StoreProductDetailResponse;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideStatus;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonStatus;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.repository.BuyingGuideProductRepository;
import com.affiliate.service.repository.ComparisonProductRepository;
import com.affiliate.service.service.ProductExpertReviewService;
import com.affiliate.service.service.ProductAttributeService;
import com.affiliate.service.service.ProductFaqService;
import com.affiliate.service.service.ProductImageService;
import com.affiliate.service.service.ProductProsConsService;
import com.affiliate.service.service.ProductRatingBreakdownService;
import com.affiliate.service.service.ProductRelationService;
import com.affiliate.service.service.ProductReviewService;
import com.affiliate.service.service.ProductService;
import com.affiliate.service.service.ProductSpecificationService;
import com.affiliate.service.service.StoreProductDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Composes the product details page payload. Every method resolves the
 * slug through resolveActiveProduct() first, which enforces the same
 * active+published visibility rule as the rest of the /store/** surface -
 * a hidden product's reviews/FAQs/related items are never reachable
 * either, even if someone guesses the right sub-resource URL.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreProductDetailServiceImpl implements StoreProductDetailService {

    private final ProductService productService;
    private final ProductImageService productImageService;
    private final ProductAttributeService productAttributeService;
    private final ProductSpecificationService productSpecificationService;
    private final ProductProsConsService productProsConsService;
    private final ProductRatingBreakdownService productRatingBreakdownService;
    private final ProductExpertReviewService productExpertReviewService;
    private final ProductFaqService productFaqService;
    private final ProductReviewService productReviewService;
    private final ProductRelationService productRelationService;
    private final BuyingGuideProductRepository buyingGuideProductRepository;
    private final ComparisonProductRepository comparisonProductRepository;

    @Override
    public StoreProductDetailResponse getDetail(String slug) {
        ProductResponse product = resolveActiveProduct(slug);

        return new StoreProductDetailResponse(
                product,
                productImageService.getByProduct(product.id()),
                productAttributeService.getByProduct(product.id()),
                productSpecificationService.getByProduct(product.id()),
                productProsConsService.getByProduct(product.id()),
                productRatingBreakdownService.getByProduct(product.id()),
                productExpertReviewService.getByProduct(product.id()).orElse(null)
        );
    }

    @Override
    public Page<ProductReviewResponse> getReviews(String slug, Pageable pageable) {
        ProductResponse product = resolveActiveProduct(slug);
        return productReviewService.getActiveByProduct(product.id(), pageable);
    }

    @Override
    public List<ProductFaqResponse> getFaqs(String slug) {
        ProductResponse product = resolveActiveProduct(slug);
        return productFaqService.getByProduct(product.id());
    }

    @Override
    public List<ProductResponse> getRelatedProducts(String slug) {
        ProductResponse product = resolveActiveProduct(slug);
        return productRelationService.getRelatedProducts(product.id()).stream()
                .filter(related -> related.active() && related.published())
                .toList();
    }

    @Override
    public List<StoreContentSummary> getBuyingGuides(String slug) {
        ProductResponse product = resolveActiveProduct(slug);
        return buyingGuideProductRepository.findByProductIdOrderByDisplayOrderAsc(product.id()).stream()
                .map(entry -> entry.getBuyingGuide())
                .filter(guide -> guide.getStatus() == BuyingGuideStatus.PUBLISHED)
                .map(this::toContentSummary)
                .toList();
    }

    @Override
    public List<StoreContentSummary> getComparisons(String slug) {
        ProductResponse product = resolveActiveProduct(slug);
        return comparisonProductRepository.findByProductIdOrderByDisplayOrderAsc(product.id()).stream()
                .map(entry -> entry.getComparison())
                .filter(comparison -> comparison.getStatus() == ComparisonStatus.PUBLISHED)
                .map(this::toContentSummary)
                .toList();
    }

    private ProductResponse resolveActiveProduct(String slug) {
        ProductResponse product = productService.getBySlug(slug);
        if (!product.active() || !product.published()) {
            throw new ProductNotFoundException(slug);
        }
        return product;
    }

    private StoreContentSummary toContentSummary(BuyingGuide guide) {
        return new StoreContentSummary(
                guide.getId(), guide.getTitle(), guide.getSlug(), guide.getExcerpt(),
                guide.getFeaturedImageUrl(), guide.getPublishedAt());
    }

    private StoreContentSummary toContentSummary(Comparison comparison) {
        return new StoreContentSummary(
                comparison.getId(), comparison.getTitle(), comparison.getSlug(), comparison.getExcerpt(),
                comparison.getFeaturedImageUrl(), comparison.getPublishedAt());
    }
}
