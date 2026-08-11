package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductSearchRequest;
import com.affiliate.service.dto.response.CategoryPageResponse;
import com.affiliate.service.dto.response.CategoryPageSectionView;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBrandSummary;
import com.affiliate.service.dto.response.StoreCategorySummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.entity.BlogArticle;
import com.affiliate.service.entity.BlogArticleStatus;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideStatus;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.CategoryPageSection;
import com.affiliate.service.entity.CategoryPageSectionType;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonStatus;
import com.affiliate.service.entity.Product;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.repository.BlogArticleRepository;
import com.affiliate.service.repository.BuyingGuideRepository;
import com.affiliate.service.repository.CategoryPageSectionRepository;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.ComparisonRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.CategoryFaqService;
import com.affiliate.service.service.CategoryPageService;
import com.affiliate.service.service.CategoryService;
import com.affiliate.service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Composes the dynamic category page payload from a category's configured
 * CategoryPageSection rows. If a category has no configured sections yet
 * (true for every category created before this page-builder existed), a
 * minimal default layout - Hero Banner + Featured Products + Product Grid -
 * is synthesized on the fly so the page still renders; nothing is persisted
 * for that fallback. See CategoryPageSectionView for which fields are
 * populated per sectionType.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryPageServiceImpl implements CategoryPageService {

    private static final int PRODUCTS_DEFAULT_LIMIT = 8;
    private static final int TOP_CATEGORIES_DEFAULT_LIMIT = 8;
    private static final int POPULAR_BRANDS_DEFAULT_LIMIT = 8;
    private static final int CONTENT_DEFAULT_LIMIT = 4;

    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;
    private final CategoryPageSectionRepository sectionRepository;
    private final ProductService productService;
    private final ProductRepository productRepository;
    private final BlogArticleRepository blogArticleRepository;
    private final BuyingGuideRepository buyingGuideRepository;
    private final ComparisonRepository comparisonRepository;
    private final CategoryFaqService categoryFaqService;

    @Override
    public CategoryPageResponse getPage(String slug) {
        CategoryResponse category = resolveActiveCategory(slug);
        List<CategoryPageSection> configured =
                sectionRepository.findByCategoryIdAndActiveTrueOrderByDisplayOrderAsc(category.id());

        List<CategoryPageSectionView> sections = configured.isEmpty()
                ? buildDefaultSections(category)
                : configured.stream().map(section -> resolveSection(category, section)).toList();

        return new CategoryPageResponse(
                category.id(), category.name(), category.slug(), category.description(), category.imageUrl(), sections);
    }

    private List<CategoryPageSectionView> buildDefaultSections(CategoryResponse category) {
        List<CategoryPageSectionView> sections = new ArrayList<>();
        sections.add(heroBannerView(category));

        List<ProductResponse> featured = searchCategoryProducts(
                category.id(), true, null, null, PRODUCTS_DEFAULT_LIMIT, Sort.by(Sort.Direction.ASC, "displayOrder"));
        if (!featured.isEmpty()) {
            sections.add(new CategoryPageSectionView(
                    CategoryPageSectionType.FEATURED_PRODUCTS, 1, "Featured Products", null, null, null, null, null,
                    featured, List.of(), List.of(), List.of(), List.of()));
        }

        sections.add(new CategoryPageSectionView(
                CategoryPageSectionType.PRODUCT_GRID, 2, null, null, null, null, null, null,
                List.of(), List.of(), List.of(), List.of(), List.of()));

        return sections;
    }

    private CategoryPageSectionView heroBannerView(CategoryResponse category) {
        return new CategoryPageSectionView(
                CategoryPageSectionType.HERO_BANNER, 0, category.name(), category.description(), category.imageUrl(),
                null, null, null, List.of(), List.of(), List.of(), List.of(), List.of());
    }

    private CategoryPageSectionView resolveSection(CategoryResponse category, CategoryPageSection section) {
        return switch (section.getSectionType()) {
            case HERO_BANNER -> new CategoryPageSectionView(
                    section.getSectionType(), section.getDisplayOrder(),
                    section.getTitle() != null ? section.getTitle() : category.name(),
                    section.getSubtitle() != null ? section.getSubtitle() : category.description(),
                    section.getImageUrl() != null ? section.getImageUrl() : category.imageUrl(),
                    section.getCtaText(), section.getCtaLink(), null,
                    List.of(), List.of(), List.of(), List.of(), List.of());

            case FEATURED_PRODUCTS -> withProducts(section, searchCategoryProducts(
                    category.id(), true, null, null, resolveLimit(section, PRODUCTS_DEFAULT_LIMIT),
                    Sort.by(Sort.Direction.ASC, "displayOrder")));

            case TRENDING_PRODUCTS -> withProducts(section, searchCategoryProducts(
                    category.id(), null, null, true, resolveLimit(section, PRODUCTS_DEFAULT_LIMIT),
                    Sort.by(Sort.Direction.ASC, "displayOrder")));

            case TOP_CATEGORIES -> withCategories(section, topCategoriesFor(category, resolveLimit(section, TOP_CATEGORIES_DEFAULT_LIMIT)));

            case POPULAR_BRANDS -> withBrands(section, popularBrandsFor(category, resolveLimit(section, POPULAR_BRANDS_DEFAULT_LIMIT)));

            case LATEST_BLOGS -> withItems(section, latestBlogsFor(category.id(), resolveLimit(section, CONTENT_DEFAULT_LIMIT)));

            case BUYING_GUIDES -> withItems(section, buyingGuidesFor(category.id(), resolveLimit(section, CONTENT_DEFAULT_LIMIT)));

            case COMPARISONS -> withItems(section, comparisonsFor(category.id(), resolveLimit(section, CONTENT_DEFAULT_LIMIT)));

            case PRODUCT_GRID -> emptyView(section);

            case SEO_CONTENT -> new CategoryPageSectionView(
                    section.getSectionType(), section.getDisplayOrder(), section.getTitle(), section.getSubtitle(),
                    null, null, null, section.getContent(),
                    List.of(), List.of(), List.of(), List.of(), List.of());

            case FAQ -> new CategoryPageSectionView(
                    section.getSectionType(), section.getDisplayOrder(), section.getTitle(), section.getSubtitle(),
                    null, null, null, null,
                    List.of(), List.of(), List.of(), List.of(), categoryFaqService.getByCategory(category.id()));
        };
    }

    private List<ProductResponse> searchCategoryProducts(
            UUID categoryId, Boolean featured, Boolean bestSeller, Boolean trending, int limit, Sort sort) {
        ProductSearchRequest criteria =
                new ProductSearchRequest(null, categoryId, null, true, featured, true, null, null, null, null, bestSeller, trending);
        return productService.search(criteria, PageRequest.of(0, limit, sort)).getContent();
    }

    private List<StoreCategorySummary> topCategoriesFor(CategoryResponse category, int limit) {
        return categoryRepository.findByParentIdOrderByDisplayOrderAsc(category.id()).stream()
                .filter(Category::isActive)
                .map(child -> new StoreCategorySummary(
                        child.getId(), child.getName(), child.getSlug(), child.getImageUrl(), category.id(),
                        productRepository.countByCategoryIdAndActiveTrueAndPublishedTrue(child.getId())))
                .sorted((a, b) -> Long.compare(b.productCount(), a.productCount()))
                .limit(limit)
                .toList();
    }

    private List<StoreBrandSummary> popularBrandsFor(CategoryResponse category, int limit) {
        List<Product> products = productRepository.findByCategoryIdAndActiveTrueAndPublishedTrue(category.id());

        Map<UUID, Brand> brandsById = products.stream()
                .map(Product::getBrand)
                .filter(brand -> brand != null && brand.isActive())
                .collect(Collectors.toMap(Brand::getId, Function.identity(), (a, b) -> a));

        Map<UUID, Long> countByBrand = products.stream()
                .filter(p -> p.getBrand() != null && p.getBrand().isActive())
                .collect(Collectors.groupingBy(p -> p.getBrand().getId(), Collectors.counting()));

        return countByBrand.entrySet().stream()
                .sorted(Map.Entry.<UUID, Long>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Brand brand = brandsById.get(entry.getKey());
                    return new StoreBrandSummary(brand.getId(), brand.getName(), brand.getSlug(), brand.getLogoUrl(), entry.getValue());
                })
                .toList();
    }

    private List<StoreContentSummary> latestBlogsFor(UUID categoryId, int limit) {
        return blogArticleRepository
                .findByStatusAndCategoryIdOrderByPublishedAtDesc(BlogArticleStatus.PUBLISHED, categoryId, PageRequest.of(0, limit))
                .stream()
                .map(this::toContentSummary)
                .toList();
    }

    private List<StoreContentSummary> buyingGuidesFor(UUID categoryId, int limit) {
        return buyingGuideRepository
                .findByStatusAndCategoryIdOrderByPublishedAtDesc(BuyingGuideStatus.PUBLISHED, categoryId, PageRequest.of(0, limit))
                .stream()
                .map(this::toContentSummary)
                .toList();
    }

    private List<StoreContentSummary> comparisonsFor(UUID categoryId, int limit) {
        return comparisonRepository
                .findByStatusAndCategoryIdOrderByPublishedAtDesc(ComparisonStatus.PUBLISHED, categoryId, PageRequest.of(0, limit))
                .stream()
                .map(this::toContentSummary)
                .toList();
    }

    private StoreContentSummary toContentSummary(BlogArticle article) {
        return new StoreContentSummary(
                article.getId(), article.getTitle(), article.getSlug(), article.getExcerpt(),
                article.getFeaturedImageUrl(), article.getPublishedAt());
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

    private CategoryPageSectionView withProducts(CategoryPageSection section, List<ProductResponse> products) {
        return new CategoryPageSectionView(
                section.getSectionType(), section.getDisplayOrder(), section.getTitle(), section.getSubtitle(),
                null, null, null, null, products, List.of(), List.of(), List.of(), List.of());
    }

    private CategoryPageSectionView withCategories(CategoryPageSection section, List<StoreCategorySummary> categories) {
        return new CategoryPageSectionView(
                section.getSectionType(), section.getDisplayOrder(), section.getTitle(), section.getSubtitle(),
                null, null, null, null, List.of(), categories, List.of(), List.of(), List.of());
    }

    private CategoryPageSectionView withBrands(CategoryPageSection section, List<StoreBrandSummary> brands) {
        return new CategoryPageSectionView(
                section.getSectionType(), section.getDisplayOrder(), section.getTitle(), section.getSubtitle(),
                null, null, null, null, List.of(), List.of(), brands, List.of(), List.of());
    }

    private CategoryPageSectionView withItems(CategoryPageSection section, List<StoreContentSummary> items) {
        return new CategoryPageSectionView(
                section.getSectionType(), section.getDisplayOrder(), section.getTitle(), section.getSubtitle(),
                null, null, null, null, List.of(), List.of(), List.of(), items, List.of());
    }

    private CategoryPageSectionView emptyView(CategoryPageSection section) {
        return new CategoryPageSectionView(
                section.getSectionType(), section.getDisplayOrder(), section.getTitle(), section.getSubtitle(),
                null, null, null, null, List.of(), List.of(), List.of(), List.of(), List.of());
    }

    private int resolveLimit(CategoryPageSection section, int defaultLimit) {
        return section.getItemLimit() != null ? section.getItemLimit() : defaultLimit;
    }

    private CategoryResponse resolveActiveCategory(String slug) {
        CategoryResponse category = categoryService.getBySlug(slug);
        if (!category.active()) {
            throw new CategoryNotFoundException(slug);
        }
        return category;
    }
}
