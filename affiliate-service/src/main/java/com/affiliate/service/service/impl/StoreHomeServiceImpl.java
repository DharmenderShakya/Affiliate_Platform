package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BlogArticleSearchRequest;
import com.affiliate.service.dto.request.BuyingGuideSearchRequest;
import com.affiliate.service.dto.request.ComparisonSearchRequest;
import com.affiliate.service.dto.request.ProductSearchRequest;
import com.affiliate.service.dto.response.BlogArticleResponse;
import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.dto.response.BuyingGuideResponse;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.dto.response.ComparisonResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBrandSummary;
import com.affiliate.service.dto.response.StoreCategorySummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.dto.response.StoreHomeResponse;
import com.affiliate.service.entity.BlogArticleStatus;
import com.affiliate.service.entity.BuyingGuideStatus;
import com.affiliate.service.entity.ComparisonStatus;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.BannerService;
import com.affiliate.service.service.BlogService;
import com.affiliate.service.service.BrandService;
import com.affiliate.service.service.BuyingGuideService;
import com.affiliate.service.service.CategoryService;
import com.affiliate.service.service.ComparisonService;
import com.affiliate.service.service.ProductService;
import com.affiliate.service.service.StoreHomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * Composes the storefront home page payload from every domain that feeds it.
 * Every product/content list is filtered to active+published at the query
 * level (never post-filtered in memory) so a draft or disabled item can
 * never leak to an anonymous visitor - see PublicProductController for the
 * same rule applied to the standalone product endpoints.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreHomeServiceImpl implements StoreHomeService {

    private static final int FEATURED_CATEGORIES_LIMIT = 8;
    private static final int TOP_CATEGORIES_LIMIT = 8;
    private static final int FEATURED_PRODUCTS_LIMIT = 8;
    private static final int TRENDING_PRODUCTS_LIMIT = 8;
    private static final int POPULAR_BRANDS_LIMIT = 8;
    private static final int CONTENT_LIMIT = 4;

    private final BannerService bannerService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final ProductService productService;
    private final ProductRepository productRepository;
    private final BlogService blogService;
    private final BuyingGuideService buyingGuideService;
    private final ComparisonService comparisonService;

    @Override
    public StoreHomeResponse getHome() {
        return new StoreHomeResponse(
                bannerService.getActive(),
                getFeaturedCategories(),
                getFeaturedProducts(),
                getTrendingProducts(),
                getTopCategories(),
                getPopularBrands(),
                getLatestBlogs(),
                getBuyingGuides(),
                getComparisons()
        );
    }

    // Top-level categories, in curator-controlled display order - the
    // storefront's "pick a department" entry points.
    private List<StoreCategorySummary> getFeaturedCategories() {
        return categoryService.getAll().stream()
                .filter(CategoryResponse::active)
                .filter(category -> category.parentId() == null)
                .limit(FEATURED_CATEGORIES_LIMIT)
                .map(this::toCategorySummary)
                .toList();
    }

    // Every active category, ranked by how many live products it actually
    // holds - a data-driven counterpart to the curated "featured" list above.
    private List<StoreCategorySummary> getTopCategories() {
        return categoryService.getAll().stream()
                .filter(CategoryResponse::active)
                .map(this::toCategorySummary)
                .sorted(Comparator.comparingLong(StoreCategorySummary::productCount).reversed())
                .limit(TOP_CATEGORIES_LIMIT)
                .toList();
    }

    private StoreCategorySummary toCategorySummary(CategoryResponse category) {
        long productCount = productRepository.countByCategoryIdAndActiveTrueAndPublishedTrue(category.id());
        return new StoreCategorySummary(
                category.id(), category.name(), category.slug(), category.imageUrl(), category.parentId(), productCount);
    }

    // Brands ranked by live product count - there's no explicit "popular"
    // signal (click/analytics tracking isn't built yet), so count stands in.
    private List<StoreBrandSummary> getPopularBrands() {
        return brandService.getAll().stream()
                .filter(BrandResponse::active)
                .map(this::toBrandSummary)
                .sorted(Comparator.comparingLong(StoreBrandSummary::productCount).reversed())
                .limit(POPULAR_BRANDS_LIMIT)
                .toList();
    }

    private StoreBrandSummary toBrandSummary(BrandResponse brand) {
        long productCount = productRepository.countByBrandIdAndActiveTrueAndPublishedTrue(brand.id());
        return new StoreBrandSummary(brand.id(), brand.name(), brand.slug(), brand.logoUrl(), productCount);
    }

    private List<ProductResponse> getFeaturedProducts() {
        ProductSearchRequest criteria =
                new ProductSearchRequest(null, null, null, true, true, true, null, null, null, null, null, null);
        Sort sort = Sort.by(Sort.Direction.ASC, "displayOrder");
        return productService.search(criteria, PageRequest.of(0, FEATURED_PRODUCTS_LIMIT, sort)).getContent();
    }

    // Admin-curated via the `trending` flag (see Product entity) - same
    // curation model as `featured`, just a separate merchandising list.
    private List<ProductResponse> getTrendingProducts() {
        ProductSearchRequest criteria =
                new ProductSearchRequest(null, null, null, true, null, true, null, null, null, null, null, true);
        Sort sort = Sort.by(Sort.Direction.ASC, "displayOrder");
        return productService.search(criteria, PageRequest.of(0, TRENDING_PRODUCTS_LIMIT, sort)).getContent();
    }

    private List<StoreContentSummary> getLatestBlogs() {
        BlogArticleSearchRequest criteria =
                new BlogArticleSearchRequest(null, null, null, null, BlogArticleStatus.PUBLISHED, null, null);
        Sort sort = Sort.by(Sort.Direction.DESC, "publishedAt");
        return blogService.search(criteria, PageRequest.of(0, CONTENT_LIMIT, sort)).getContent().stream()
                .map(this::toContentSummary)
                .toList();
    }

    private List<StoreContentSummary> getBuyingGuides() {
        BuyingGuideSearchRequest criteria =
                new BuyingGuideSearchRequest(null, null, null, null, BuyingGuideStatus.PUBLISHED, null, null);
        Sort sort = Sort.by(Sort.Direction.DESC, "publishedAt");
        return buyingGuideService.search(criteria, PageRequest.of(0, CONTENT_LIMIT, sort)).getContent().stream()
                .map(this::toContentSummary)
                .toList();
    }

    private List<StoreContentSummary> getComparisons() {
        ComparisonSearchRequest criteria =
                new ComparisonSearchRequest(null, null, null, null, ComparisonStatus.PUBLISHED, null, null);
        Sort sort = Sort.by(Sort.Direction.DESC, "publishedAt");
        return comparisonService.search(criteria, PageRequest.of(0, CONTENT_LIMIT, sort)).getContent().stream()
                .map(this::toContentSummary)
                .toList();
    }

    private StoreContentSummary toContentSummary(BlogArticleResponse article) {
        return new StoreContentSummary(
                article.id(), article.title(), article.slug(), article.excerpt(),
                article.featuredImageUrl(), article.publishedAt());
    }

    private StoreContentSummary toContentSummary(BuyingGuideResponse guide) {
        return new StoreContentSummary(
                guide.id(), guide.title(), guide.slug(), guide.excerpt(),
                guide.featuredImageUrl(), guide.publishedAt());
    }

    private StoreContentSummary toContentSummary(ComparisonResponse comparison) {
        return new StoreContentSummary(
                comparison.id(), comparison.title(), comparison.slug(), comparison.excerpt(),
                comparison.featuredImageUrl(), comparison.publishedAt());
    }
}
