package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductSearchRequest;
import com.affiliate.service.dto.response.BrandReviewResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBrandDetailResponse;
import com.affiliate.service.dto.response.StoreBrandSummary;
import com.affiliate.service.dto.response.BrandFaqResponse;
import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.dto.response.StoreCategorySummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.entity.BlogArticle;
import com.affiliate.service.entity.BlogArticleStatus;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideStatus;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonStatus;
import com.affiliate.service.entity.Product;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.repository.BlogArticleRepository;
import com.affiliate.service.repository.BuyingGuideProductRepository;
import com.affiliate.service.repository.ComparisonProductRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.BrandExpertReviewService;
import com.affiliate.service.service.BrandFaqService;
import com.affiliate.service.service.BrandProsConsService;
import com.affiliate.service.service.BrandReviewService;
import com.affiliate.service.service.BrandService;
import com.affiliate.service.service.ProductService;
import com.affiliate.service.service.StoreBrandDetailService;
import com.affiliate.service.util.ProductSortResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Composes the brand page payload. Every method resolves the slug through
 * resolveActiveBrand() first, enforcing the same visibility rule as the
 * rest of /store/** - a hidden brand's products/reviews/etc are never
 * reachable either. See StoreProductDetailServiceImpl for the same pattern
 * applied to products.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreBrandDetailServiceImpl implements StoreBrandDetailService {

    private static final int RAIL_SIZE = 8;
    private static final int CATEGORY_LIMIT = 12;
    private static final int RELATED_BRAND_LIMIT = 8;
    private static final int CONTENT_LIMIT = 4;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final BrandService brandService;
    private final ProductService productService;
    private final ProductRepository productRepository;
    private final BrandProsConsService brandProsConsService;
    private final BrandExpertReviewService brandExpertReviewService;
    private final BrandReviewService brandReviewService;
    private final BrandFaqService brandFaqService;
    private final BuyingGuideProductRepository buyingGuideProductRepository;
    private final ComparisonProductRepository comparisonProductRepository;
    private final BlogArticleRepository blogArticleRepository;

    @Override
    public StoreBrandDetailResponse getDetail(String slug) {
        BrandResponse brand = resolveActiveBrand(slug);
        List<Product> brandProducts = productRepository.findByBrandIdAndActiveTrueAndPublishedTrue(brand.id());

        return new StoreBrandDetailResponse(
                brand,
                brandProducts.size(),
                buildCategorySummaries(brandProducts),
                searchBrandProducts(brand.id(), true, null, null, Sort.by(Sort.Direction.ASC, "displayOrder")),
                searchBrandProducts(brand.id(), null, null, null, Sort.by(Sort.Direction.DESC, "createdAt")),
                searchBrandProducts(brand.id(), null, true, null, Sort.by(Sort.Direction.ASC, "displayOrder")),
                searchBrandProducts(brand.id(), null, null, null, Sort.by(Sort.Direction.DESC, "rating")),
                brandProsConsService.getByBrand(brand.id()),
                brandExpertReviewService.getByBrand(brand.id()).orElse(null),
                buildRelatedBrands(brand.id(), brandProducts)
        );
    }

    @Override
    public Page<ProductResponse> getProducts(String slug, String keyword, String sort, Integer page, Integer size) {
        BrandResponse brand = resolveActiveBrand(slug);
        ProductSearchRequest criteria =
                new ProductSearchRequest(keyword, null, brand.id(), true, null, true, null, null, null, null, null, null);

        int resolvedPage = page != null && page >= 0 ? page : 0;
        int resolvedSize = size != null && size > 0 ? Math.min(size, 100) : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(resolvedPage, resolvedSize, ProductSortResolver.resolve(sort));

        return productService.search(criteria, pageable);
    }

    @Override
    public Page<BrandReviewResponse> getReviews(String slug, Pageable pageable) {
        BrandResponse brand = resolveActiveBrand(slug);
        return brandReviewService.getActiveByBrand(brand.id(), pageable);
    }

    @Override
    public List<BrandFaqResponse> getFaqs(String slug) {
        BrandResponse brand = resolveActiveBrand(slug);
        return brandFaqService.getByBrand(brand.id());
    }

    @Override
    public List<StoreContentSummary> getBuyingGuides(String slug) {
        List<UUID> productIds = brandProductIds(slug);
        return buyingGuideProductRepository.findByProductIdInOrderByDisplayOrderAsc(productIds).stream()
                .map(entry -> entry.getBuyingGuide())
                .distinct()
                .filter(guide -> guide.getStatus() == BuyingGuideStatus.PUBLISHED)
                .limit(CONTENT_LIMIT)
                .map(this::toContentSummary)
                .toList();
    }

    @Override
    public List<StoreContentSummary> getComparisons(String slug) {
        List<UUID> productIds = brandProductIds(slug);
        return comparisonProductRepository.findByProductIdInOrderByDisplayOrderAsc(productIds).stream()
                .map(entry -> entry.getComparison())
                .distinct()
                .filter(comparison -> comparison.getStatus() == ComparisonStatus.PUBLISHED)
                .limit(CONTENT_LIMIT)
                .map(this::toContentSummary)
                .toList();
    }

    @Override
    public List<StoreContentSummary> getBlogs(String slug) {
        BrandResponse brand = resolveActiveBrand(slug);
        List<Product> brandProducts = productRepository.findByBrandIdAndActiveTrueAndPublishedTrue(brand.id());
        List<UUID> categoryIds = distinctCategoryIds(brandProducts);

        if (categoryIds.isEmpty()) {
            return List.of();
        }

        return blogArticleRepository.findByStatusAndCategoryIdInOrderByPublishedAtDesc(BlogArticleStatus.PUBLISHED, categoryIds)
                .stream()
                .limit(CONTENT_LIMIT)
                .map(this::toContentSummary)
                .toList();
    }

    private List<ProductResponse> searchBrandProducts(
            UUID brandId, Boolean featured, Boolean bestSeller, Boolean trending, Sort sort) {
        ProductSearchRequest criteria =
                new ProductSearchRequest(null, null, brandId, true, featured, true, null, null, null, null, bestSeller, trending);
        return productService.search(criteria, PageRequest.of(0, RAIL_SIZE, sort)).getContent();
    }

    private List<StoreCategorySummary> buildCategorySummaries(List<Product> brandProducts) {
        Map<UUID, Category> categoriesById = brandProducts.stream()
                .map(Product::getCategory)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Category::getId, Function.identity(), (a, b) -> a));

        Map<UUID, Long> countByCategory = brandProducts.stream()
                .filter(p -> p.getCategory() != null)
                .collect(Collectors.groupingBy(p -> p.getCategory().getId(), Collectors.counting()));

        return countByCategory.entrySet().stream()
                .sorted(Map.Entry.<UUID, Long>comparingByValue().reversed())
                .limit(CATEGORY_LIMIT)
                .map(entry -> {
                    Category category = categoriesById.get(entry.getKey());
                    return new StoreCategorySummary(
                            category.getId(), category.getName(), category.getSlug(), category.getImageUrl(),
                            category.getParent() != null ? category.getParent().getId() : null, entry.getValue());
                })
                .toList();
    }

    private List<StoreBrandSummary> buildRelatedBrands(UUID excludedBrandId, List<Product> brandProducts) {
        List<UUID> categoryIds = distinctCategoryIds(brandProducts);
        if (categoryIds.isEmpty()) {
            return List.of();
        }

        List<Product> productsFromOtherBrands = productRepository
                .findByCategoryIdInAndActiveTrueAndPublishedTrueAndBrandIdNot(categoryIds, excludedBrandId);

        Map<UUID, Brand> brandsById = productsFromOtherBrands.stream()
                .map(Product::getBrand)
                .filter(brand -> brand != null && brand.isActive())
                .collect(Collectors.toMap(Brand::getId, Function.identity(), (a, b) -> a));

        Map<UUID, Long> countByBrand = productsFromOtherBrands.stream()
                .filter(p -> p.getBrand() != null && p.getBrand().isActive())
                .collect(Collectors.groupingBy(p -> p.getBrand().getId(), Collectors.counting()));

        return countByBrand.entrySet().stream()
                .sorted(Map.Entry.<UUID, Long>comparingByValue().reversed())
                .limit(RELATED_BRAND_LIMIT)
                .map(entry -> {
                    Brand brand = brandsById.get(entry.getKey());
                    return new StoreBrandSummary(brand.getId(), brand.getName(), brand.getSlug(), brand.getLogoUrl(), entry.getValue());
                })
                .toList();
    }

    private List<UUID> distinctCategoryIds(List<Product> products) {
        return products.stream()
                .map(Product::getCategory)
                .filter(Objects::nonNull)
                .map(Category::getId)
                .distinct()
                .toList();
    }

    private List<UUID> brandProductIds(String slug) {
        BrandResponse brand = resolveActiveBrand(slug);
        return productRepository.findByBrandIdAndActiveTrueAndPublishedTrue(brand.id()).stream()
                .map(Product::getId)
                .toList();
    }

    private BrandResponse resolveActiveBrand(String slug) {
        BrandResponse brand = brandService.getBySlug(slug);
        if (!brand.active()) {
            throw new BrandNotFoundException(slug);
        }
        return brand;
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

    private StoreContentSummary toContentSummary(BlogArticle article) {
        return new StoreContentSummary(
                article.getId(), article.getTitle(), article.getSlug(), article.getExcerpt(),
                article.getFeaturedImageUrl(), article.getPublishedAt());
    }
}
