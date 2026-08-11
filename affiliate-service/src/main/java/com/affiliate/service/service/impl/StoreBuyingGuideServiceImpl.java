package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BuyingGuideSearchRequest;
import com.affiliate.service.dto.response.BuyingGuideProductView;
import com.affiliate.service.dto.response.BuyingGuideSectionResponse;
import com.affiliate.service.dto.response.ProductProsConsResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBuyingGuideDetailResponse;
import com.affiliate.service.dto.response.StoreBuyingGuideSummary;
import com.affiliate.service.dto.response.StoreCategorySummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.dto.response.TagResponse;
import com.affiliate.service.entity.BlogArticleStatus;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideProduct;
import com.affiliate.service.entity.BuyingGuideSection;
import com.affiliate.service.entity.BuyingGuideStatus;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonStatus;
import com.affiliate.service.entity.Product;
import com.affiliate.service.exception.BuyingGuideNotFoundException;
import com.affiliate.service.mapper.ProductMapper;
import com.affiliate.service.repository.BlogArticleRepository;
import com.affiliate.service.repository.BuyingGuideProductRepository;
import com.affiliate.service.repository.BuyingGuideRepository;
import com.affiliate.service.repository.BuyingGuideSectionRepository;
import com.affiliate.service.repository.BuyingGuideSpecification;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.ComparisonProductRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.BuyingGuideExpertReviewService;
import com.affiliate.service.service.BuyingGuideFaqService;
import com.affiliate.service.service.ProductProsConsService;
import com.affiliate.service.service.StoreBuyingGuideService;
import com.affiliate.service.util.BuyingGuideSortResolver;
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
 * Composes the public /store/buying-guides surface. Every method resolves
 * the slug through resolvePublishedGuide() first (or filters to PUBLISHED
 * in bulk queries), enforcing the same visibility rule as the rest of
 * /store/** - a draft/scheduled guide is never reachable publicly.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreBuyingGuideServiceImpl implements StoreBuyingGuideService {

    private static final int RELATED_CATEGORY_LIMIT = 6;
    private static final int RELATED_PRODUCT_LIMIT = 8;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final BuyingGuideRepository buyingGuideRepository;
    private final BuyingGuideProductRepository buyingGuideProductRepository;
    private final BuyingGuideSectionRepository buyingGuideSectionRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ComparisonProductRepository comparisonProductRepository;
    private final BlogArticleRepository blogArticleRepository;
    private final BuyingGuideFaqService buyingGuideFaqService;
    private final BuyingGuideExpertReviewService buyingGuideExpertReviewService;
    private final ProductProsConsService productProsConsService;
    private final ProductMapper productMapper;

    @Override
    public Page<StoreBuyingGuideSummary> search(String keyword, UUID categoryId, String sort, int page, int size) {
        int resolvedPage = Math.max(page, 0);
        int resolvedSize = size > 0 ? Math.min(size, 100) : DEFAULT_PAGE_SIZE;

        if (BuyingGuideSortResolver.isComputedRatingSort(sort)) {
            return searchSortedByRating(keyword, categoryId, resolvedPage, resolvedSize);
        }

        Pageable pageable = PageRequest.of(resolvedPage, resolvedSize, BuyingGuideSortResolver.resolve(sort));
        return findFiltered(keyword, categoryId, pageable).map(this::toSummary);
    }

    @Override
    public StoreBuyingGuideDetailResponse getDetail(String slug) {
        BuyingGuide guide = resolvePublishedGuide(slug);
        List<BuyingGuideProductView> products = productViewsFor(guide);
        List<UUID> recommendedProductIds = products.stream().map(view -> view.product().id()).toList();
        Category category = guide.getCategory();

        return new StoreBuyingGuideDetailResponse(
                guide.getId(),
                guide.getTitle(),
                guide.getSlug(),
                guide.getExcerpt(),
                guide.getContent(),
                guide.getFeaturedImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                category != null ? category.getSlug() : null,
                authorName(guide),
                guide.getTags().stream()
                        .map(tag -> new TagResponse(tag.getId(), tag.getName(), tag.getSlug(), tag.getDescription()))
                        .sorted(Comparator.comparing(TagResponse::name))
                        .toList(),
                sectionsFor(guide),
                products,
                buyingGuideFaqService.getByGuide(guide.getId()),
                buyingGuideExpertReviewService.getByGuide(guide.getId()).orElse(null),
                relatedProducts(category, recommendedProductIds),
                relatedCategories(category),
                guide.getPublishedAt(),
                guide.getUpdatedAt(),
                ReadingTimeCalculator.calculateMinutes(guide.getContent()),
                guide.getViewCount()
        );
    }

    @Override
    public List<BuyingGuideProductView> getProducts(String slug) {
        return productViewsFor(resolvePublishedGuide(slug));
    }

    @Override
    public List<StoreBuyingGuideSummary> getRelated(String slug, int limit) {
        BuyingGuide guide = resolvePublishedGuide(slug);
        if (guide.getCategory() == null) {
            return List.of();
        }
        return buyingGuideRepository
                .findByStatusAndCategoryIdAndIdNot(BuyingGuideStatus.PUBLISHED, guide.getCategory().getId(), guide.getId())
                .stream()
                .limit(limit)
                .map(this::toSummary)
                .toList();
    }

    @Override
    public List<StoreContentSummary> getComparisons(String slug, int limit) {
        List<UUID> productIds = recommendedProductIds(resolvePublishedGuide(slug));
        if (productIds.isEmpty()) {
            return List.of();
        }
        return comparisonProductRepository.findByProductIdInOrderByDisplayOrderAsc(productIds).stream()
                .map(entry -> entry.getComparison())
                .distinct()
                .filter(comparison -> comparison.getStatus() == ComparisonStatus.PUBLISHED)
                .limit(limit)
                .map(this::toContentSummary)
                .toList();
    }

    @Override
    public List<StoreContentSummary> getBlogs(String slug, int limit) {
        BuyingGuide guide = resolvePublishedGuide(slug);
        if (guide.getCategory() == null) {
            return List.of();
        }
        return blogArticleRepository
                .findByStatusAndCategoryIdOrderByPublishedAtDesc(BlogArticleStatus.PUBLISHED, guide.getCategory().getId(), PageRequest.of(0, limit))
                .stream()
                .map(article -> new StoreContentSummary(
                        article.getId(), article.getTitle(), article.getSlug(), article.getExcerpt(),
                        article.getFeaturedImageUrl(), article.getPublishedAt()))
                .toList();
    }

    private Page<StoreBuyingGuideSummary> searchSortedByRating(String keyword, UUID categoryId, int page, int size) {
        List<BuyingGuide> all = findFiltered(keyword, categoryId, PageRequest.of(0, Integer.MAX_VALUE)).getContent();

        List<StoreBuyingGuideSummary> sorted = all.stream()
                .map(this::toSummary)
                .sorted(Comparator.comparing(
                        (StoreBuyingGuideSummary s) -> s.rating() != null ? s.rating() : BigDecimal.ZERO).reversed())
                .toList();

        int from = Math.min(page * size, sorted.size());
        int to = Math.min(from + size, sorted.size());
        return new PageImpl<>(sorted.subList(from, to), PageRequest.of(page, size), sorted.size());
    }

    private Page<BuyingGuide> findFiltered(String keyword, UUID categoryId, Pageable pageable) {
        BuyingGuideSearchRequest criteria =
                new BuyingGuideSearchRequest(keyword, categoryId, null, null, BuyingGuideStatus.PUBLISHED, null, null);
        return buyingGuideRepository.findAll(BuyingGuideSpecification.fromCriteria(criteria), pageable);
    }

    private List<BuyingGuideProductView> productViewsFor(BuyingGuide guide) {
        return buyingGuideProductRepository.findByBuyingGuideIdOrderByDisplayOrderAsc(guide.getId()).stream()
                .map(this::toProductView)
                .toList();
    }

    private BuyingGuideProductView toProductView(BuyingGuideProduct item) {
        Product product = item.getProduct();
        ProductResponse productResponse = productMapper.toResponse(product);
        List<ProductProsConsResponse> prosAndCons = productProsConsService.getByProduct(product.getId());

        return new BuyingGuideProductView(
                item.getId(),
                item.getDisplayOrder(),
                item.getRecommendationLabel(),
                item.getNote(),
                item.getBadge(),
                item.getEditorScore(),
                item.getBestFor(),
                item.getKeyFeature(),
                productResponse,
                prosAndCons
        );
    }

    private List<UUID> recommendedProductIds(BuyingGuide guide) {
        return buyingGuideProductRepository.findByBuyingGuideIdOrderByDisplayOrderAsc(guide.getId()).stream()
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

    private List<BuyingGuideSectionResponse> sectionsFor(BuyingGuide guide) {
        return buyingGuideSectionRepository.findByBuyingGuideIdOrderByDisplayOrderAsc(guide.getId()).stream()
                .map(this::toSectionResponse)
                .toList();
    }

    private BuyingGuideSectionResponse toSectionResponse(BuyingGuideSection section) {
        return new BuyingGuideSectionResponse(
                section.getId(), section.getBuyingGuide().getId(), section.getTitle(), section.getContent(), section.getDisplayOrder());
    }

    private StoreBuyingGuideSummary toSummary(BuyingGuide guide) {
        List<BuyingGuideProduct> products = buyingGuideProductRepository.findByBuyingGuideIdOrderByDisplayOrderAsc(guide.getId());
        Category category = guide.getCategory();

        return new StoreBuyingGuideSummary(
                guide.getId(),
                guide.getTitle(),
                guide.getSlug(),
                guide.getExcerpt(),
                guide.getFeaturedImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                category != null ? category.getSlug() : null,
                authorName(guide),
                guide.getPublishedAt(),
                guide.getUpdatedAt(),
                ReadingTimeCalculator.calculateMinutes(guide.getContent()),
                products.size(),
                averageRating(products),
                guide.isFeatured()
        );
    }

    private BigDecimal averageRating(List<BuyingGuideProduct> products) {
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

    private StoreContentSummary toContentSummary(Comparison comparison) {
        return new StoreContentSummary(
                comparison.getId(), comparison.getTitle(), comparison.getSlug(), comparison.getExcerpt(),
                comparison.getFeaturedImageUrl(), comparison.getPublishedAt());
    }

    private String authorName(BuyingGuide guide) {
        return guide.getAuthor() != null ? guide.getAuthor().getFirstName() + " " + guide.getAuthor().getLastName() : null;
    }

    private BuyingGuide resolvePublishedGuide(String slug) {
        BuyingGuide guide = buyingGuideRepository.findBySlug(slug)
                .orElseThrow(() -> new BuyingGuideNotFoundException(slug));
        if (guide.getStatus() != BuyingGuideStatus.PUBLISHED) {
            throw new BuyingGuideNotFoundException(slug);
        }
        return guide;
    }
}
