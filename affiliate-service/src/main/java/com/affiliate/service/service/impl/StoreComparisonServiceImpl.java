package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ComparisonSearchRequest;
import com.affiliate.service.dto.response.ComparisonAttributeResponse;
import com.affiliate.service.dto.response.ComparisonProductView;
import com.affiliate.service.dto.response.ComparisonSectionResponse;
import com.affiliate.service.dto.response.ComparisonWinnerResponse;
import com.affiliate.service.dto.response.ProductProsConsResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreCategorySummary;
import com.affiliate.service.dto.response.StoreComparisonDetailResponse;
import com.affiliate.service.dto.response.StoreComparisonProductBrief;
import com.affiliate.service.dto.response.StoreComparisonSummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.dto.response.TagResponse;
import com.affiliate.service.entity.BlogArticleStatus;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideStatus;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonAttribute;
import com.affiliate.service.entity.ComparisonAttributeValue;
import com.affiliate.service.entity.ComparisonProduct;
import com.affiliate.service.entity.ComparisonSection;
import com.affiliate.service.entity.ComparisonStatus;
import com.affiliate.service.entity.Product;
import com.affiliate.service.exception.ComparisonNotFoundException;
import com.affiliate.service.mapper.ComparisonMapper;
import com.affiliate.service.mapper.ProductMapper;
import com.affiliate.service.repository.BlogArticleRepository;
import com.affiliate.service.repository.BuyingGuideProductRepository;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.ComparisonAttributeRepository;
import com.affiliate.service.repository.ComparisonAttributeValueRepository;
import com.affiliate.service.repository.ComparisonProductRepository;
import com.affiliate.service.repository.ComparisonRepository;
import com.affiliate.service.repository.ComparisonSectionRepository;
import com.affiliate.service.repository.ComparisonSpecification;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.ComparisonFaqService;
import com.affiliate.service.service.ComparisonService;
import com.affiliate.service.service.ProductProsConsService;
import com.affiliate.service.service.StoreComparisonService;
import com.affiliate.service.util.ComparisonSortResolver;
import com.affiliate.service.util.ReadingTimeCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Composes the public /store/comparisons surface. Every method resolves the
 * slug through resolvePublishedComparison() first (or filters to PUBLISHED
 * in bulk queries), enforcing the same visibility rule as the rest of
 * /store/** - a draft/scheduled comparison is never reachable publicly.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreComparisonServiceImpl implements StoreComparisonService {

    private static final int RELATED_CATEGORY_LIMIT = 6;
    private static final int RELATED_PRODUCT_LIMIT = 8;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final ComparisonRepository comparisonRepository;
    private final ComparisonProductRepository comparisonProductRepository;
    private final ComparisonSectionRepository comparisonSectionRepository;
    private final ComparisonAttributeRepository comparisonAttributeRepository;
    private final ComparisonAttributeValueRepository comparisonAttributeValueRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final BuyingGuideProductRepository buyingGuideProductRepository;
    private final BlogArticleRepository blogArticleRepository;
    private final ComparisonFaqService comparisonFaqService;
    private final ProductProsConsService productProsConsService;
    private final ComparisonService comparisonService;
    private final ComparisonMapper comparisonMapper;
    private final ProductMapper productMapper;

    @Override
    public Page<StoreComparisonSummary> search(String keyword, UUID categoryId, UUID brandId, String sort, int page, int size) {
        int resolvedPage = Math.max(page, 0);
        int resolvedSize = size > 0 ? Math.min(size, 100) : DEFAULT_PAGE_SIZE;

        if (brandId != null || ComparisonSortResolver.isComputedRatingSort(sort)) {
            return searchInMemory(keyword, categoryId, brandId, sort, resolvedPage, resolvedSize);
        }

        Pageable pageable = PageRequest.of(resolvedPage, resolvedSize, ComparisonSortResolver.resolve(sort));
        return findFiltered(keyword, categoryId, pageable).map(this::toSummary);
    }

    @Override
    public StoreComparisonDetailResponse getDetail(String slug) {
        Comparison comparison = resolvePublishedComparison(slug);
        List<ComparisonProductView> products = productViewsFor(comparison);
        List<UUID> comparedProductIds = products.stream().map(view -> view.product().id()).toList();
        Category category = comparison.getCategory();

        List<ComparisonAttribute> attributes = comparisonAttributeRepository.findByComparisonIdOrderByDisplayOrderAsc(comparison.getId());
        List<ComparisonAttributeValue> attributeValues =
                comparisonAttributeValueRepository.findByComparisonAttribute_Comparison_Id(comparison.getId());
        List<ComparisonAttributeResponse> attributeResponses = attributes.stream()
                .map(attribute -> comparisonMapper.toAttributeResponse(attribute, attributeValues))
                .toList();

        ComparisonWinnerResponse winner = comparisonService.getWinnerRecommendation(comparison.getId());

        return new StoreComparisonDetailResponse(
                comparison.getId(),
                comparison.getTitle(),
                comparison.getSlug(),
                comparison.getExcerpt(),
                comparison.getContent(),
                comparison.getFeaturedImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                category != null ? category.getSlug() : null,
                authorName(comparison),
                comparison.getTags().stream()
                        .map(tag -> new TagResponse(tag.getId(), tag.getName(), tag.getSlug(), tag.getDescription()))
                        .sorted(Comparator.comparing(TagResponse::name))
                        .toList(),
                sectionsFor(comparison),
                products,
                attributeResponses,
                winner,
                comparisonFaqService.getByComparison(comparison.getId()),
                relatedProducts(category, comparedProductIds),
                relatedCategories(category),
                comparison.getPublishedAt(),
                comparison.getUpdatedAt(),
                ReadingTimeCalculator.calculateMinutes(comparison.getContent()),
                comparison.getViewCount()
        );
    }

    @Override
    public List<ComparisonProductView> getProducts(String slug) {
        return productViewsFor(resolvePublishedComparison(slug));
    }

    @Override
    public List<StoreComparisonSummary> getRelated(String slug, int limit) {
        Comparison comparison = resolvePublishedComparison(slug);
        if (comparison.getCategory() == null) {
            return List.of();
        }
        return comparisonRepository
                .findByStatusAndCategoryIdAndIdNot(ComparisonStatus.PUBLISHED, comparison.getCategory().getId(), comparison.getId())
                .stream()
                .limit(limit)
                .map(this::toSummary)
                .toList();
    }

    @Override
    public List<StoreContentSummary> getBuyingGuides(String slug, int limit) {
        List<UUID> productIds = comparedProductIds(resolvePublishedComparison(slug));
        if (productIds.isEmpty()) {
            return List.of();
        }
        return buyingGuideProductRepository.findByProductIdInOrderByDisplayOrderAsc(productIds).stream()
                .map(entry -> entry.getBuyingGuide())
                .distinct()
                .filter(guide -> guide.getStatus() == BuyingGuideStatus.PUBLISHED)
                .limit(limit)
                .map(this::toContentSummary)
                .toList();
    }

    @Override
    public List<StoreContentSummary> getBlogs(String slug, int limit) {
        Comparison comparison = resolvePublishedComparison(slug);
        if (comparison.getCategory() == null) {
            return List.of();
        }
        return blogArticleRepository
                .findByStatusAndCategoryIdOrderByPublishedAtDesc(BlogArticleStatus.PUBLISHED, comparison.getCategory().getId(), PageRequest.of(0, limit))
                .stream()
                .map(article -> new StoreContentSummary(
                        article.getId(), article.getTitle(), article.getSlug(), article.getExcerpt(),
                        article.getFeaturedImageUrl(), article.getPublishedAt()))
                .toList();
    }

    // brand has no Specification/DB-column support (it lives on the compared
    // products, not the comparison itself) and "rating" is computed, not a
    // column - both paths fetch the full filtered set once and paginate/sort
    // in memory, mirroring StoreBuyingGuideServiceImpl's rating-sort handling.
    private Page<StoreComparisonSummary> searchInMemory(String keyword, UUID categoryId, UUID brandId, String sort, int page, int size) {
        List<Comparison> all = findFiltered(keyword, categoryId, PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        List<Comparison> filtered = brandId != null
                ? all.stream().filter(comparison -> comparisonHasBrand(comparison, brandId)).toList()
                : all;

        List<StoreComparisonSummary> summaries = ComparisonSortResolver.isComputedRatingSort(sort)
                ? filtered.stream().map(this::toSummary)
                        .sorted(Comparator.comparing(
                                (StoreComparisonSummary s) -> s.rating() != null ? s.rating() : BigDecimal.ZERO).reversed())
                        .toList()
                : filtered.stream().sorted(comparisonComparator(sort)).map(this::toSummary).toList();

        int from = Math.min(page * size, summaries.size());
        int to = Math.min(from + size, summaries.size());
        return new PageImpl<>(summaries.subList(from, to), PageRequest.of(page, size), summaries.size());
    }

    private Comparator<Comparison> comparisonComparator(String sort) {
        if (sort == null) {
            return Comparator.comparing(Comparison::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        }
        return switch (sort.trim().toLowerCase()) {
            case "popularity" -> Comparator.comparingLong(Comparison::getViewCount).reversed();
            case "az" -> Comparator.comparing(Comparison::getTitle, String.CASE_INSENSITIVE_ORDER);
            case "za" -> Comparator.comparing(Comparison::getTitle, String.CASE_INSENSITIVE_ORDER).reversed();
            default -> Comparator.comparing(Comparison::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        };
    }

    private boolean comparisonHasBrand(Comparison comparison, UUID brandId) {
        return comparisonProductRepository.findByComparisonIdOrderByDisplayOrderAsc(comparison.getId()).stream()
                .anyMatch(item -> item.getProduct().getBrand() != null && item.getProduct().getBrand().getId().equals(brandId));
    }

    private Page<Comparison> findFiltered(String keyword, UUID categoryId, Pageable pageable) {
        ComparisonSearchRequest criteria =
                new ComparisonSearchRequest(keyword, categoryId, null, null, ComparisonStatus.PUBLISHED, null, null);
        return comparisonRepository.findAll(ComparisonSpecification.fromCriteria(criteria), pageable);
    }

    private List<ComparisonProductView> productViewsFor(Comparison comparison) {
        return comparisonProductRepository.findByComparisonIdOrderByDisplayOrderAsc(comparison.getId()).stream()
                .map(this::toProductView)
                .toList();
    }

    private ComparisonProductView toProductView(ComparisonProduct item) {
        Product product = item.getProduct();
        ProductResponse productResponse = productMapper.toResponse(product);
        List<ProductProsConsResponse> prosAndCons = productProsConsService.getByProduct(product.getId());

        return new ComparisonProductView(
                item.getId(),
                item.getDisplayOrder(),
                item.getHighlightLabel(),
                item.getNote(),
                item.getBadge(),
                item.getOverallScore(),
                item.getPerformanceScore(),
                item.getComfortScore(),
                item.getDurabilityScore(),
                item.getDesignScore(),
                item.getValueScore(),
                productResponse,
                prosAndCons
        );
    }

    private List<UUID> comparedProductIds(Comparison comparison) {
        return comparisonProductRepository.findByComparisonIdOrderByDisplayOrderAsc(comparison.getId()).stream()
                .map(item -> item.getProduct().getId())
                .toList();
    }

    private List<ProductResponse> relatedProducts(Category category, List<UUID> excludeProductIds) {
        if (category == null) {
            return List.of();
        }
        return productRepository.findByCategoryIdAndActiveTrueAndPublishedTrue(category.getId()).stream()
                .filter(product -> !excludeProductIds.contains(product.getId()))
                .limit(RELATED_PRODUCT_LIMIT)
                .map(productMapper::toResponse)
                .toList();
    }

    private List<StoreCategorySummary> relatedCategories(Category category) {
        if (category == null) {
            return List.of();
        }
        Category parent = category.getParent();
        List<Category> siblings = parent != null
                ? categoryRepository.findByParentIdOrderByDisplayOrderAsc(parent.getId())
                : categoryRepository.findByParentIsNullOrderByDisplayOrderAsc();

        return siblings.stream()
                .filter(Category::isActive)
                .filter(sibling -> !sibling.getId().equals(category.getId()))
                .limit(RELATED_CATEGORY_LIMIT)
                .map(sibling -> new StoreCategorySummary(
                        sibling.getId(), sibling.getName(), sibling.getSlug(), sibling.getImageUrl(),
                        sibling.getParent() != null ? sibling.getParent().getId() : null,
                        productRepository.countByCategoryIdAndActiveTrueAndPublishedTrue(sibling.getId())))
                .toList();
    }

    private List<ComparisonSectionResponse> sectionsFor(Comparison comparison) {
        return comparisonSectionRepository.findByComparisonIdOrderByDisplayOrderAsc(comparison.getId()).stream()
                .map(this::toSectionResponse)
                .toList();
    }

    private ComparisonSectionResponse toSectionResponse(ComparisonSection section) {
        return new ComparisonSectionResponse(
                section.getId(), section.getComparison().getId(), section.getTitle(), section.getContent(), section.getDisplayOrder());
    }

    private StoreComparisonSummary toSummary(Comparison comparison) {
        List<ComparisonProduct> products = comparisonProductRepository.findByComparisonIdOrderByDisplayOrderAsc(comparison.getId());
        Category category = comparison.getCategory();

        List<StoreComparisonProductBrief> briefs = products.stream()
                .map(item -> new StoreComparisonProductBrief(
                        item.getProduct().getId(), item.getProduct().getName(), item.getProduct().getSlug(), item.getProduct().getImageUrl()))
                .toList();

        return new StoreComparisonSummary(
                comparison.getId(),
                comparison.getTitle(),
                comparison.getSlug(),
                comparison.getExcerpt(),
                comparison.getFeaturedImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                category != null ? category.getSlug() : null,
                authorName(comparison),
                comparison.getPublishedAt(),
                comparison.getUpdatedAt(),
                ReadingTimeCalculator.calculateMinutes(comparison.getContent()),
                briefs,
                averageRating(products),
                comparison.isFeatured()
        );
    }

    private BigDecimal averageRating(List<ComparisonProduct> products) {
        List<BigDecimal> ratings = products.stream()
                .map(item -> item.getProduct().getRating())
                .filter(rating -> rating != null)
                .toList();

        if (ratings.isEmpty()) {
            return null;
        }

        BigDecimal sum = ratings.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(ratings.size()), 2, RoundingMode.HALF_UP);
    }

    private StoreContentSummary toContentSummary(BuyingGuide guide) {
        return new StoreContentSummary(
                guide.getId(), guide.getTitle(), guide.getSlug(), guide.getExcerpt(), guide.getFeaturedImageUrl(), guide.getPublishedAt());
    }

    private String authorName(Comparison comparison) {
        return comparison.getAuthor() != null
                ? comparison.getAuthor().getFirstName() + " " + comparison.getAuthor().getLastName()
                : null;
    }

    private Comparison resolvePublishedComparison(String slug) {
        Comparison comparison = comparisonRepository.findBySlug(slug)
                .orElseThrow(() -> new ComparisonNotFoundException(slug));
        if (comparison.getStatus() != ComparisonStatus.PUBLISHED) {
            throw new ComparisonNotFoundException(slug);
        }
        return comparison;
    }
}
