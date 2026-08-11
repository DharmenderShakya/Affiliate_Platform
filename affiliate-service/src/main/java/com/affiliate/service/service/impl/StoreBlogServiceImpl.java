package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BlogArticleSearchRequest;
import com.affiliate.service.dto.response.BlogCategorySummary;
import com.affiliate.service.dto.response.BlogTagSummary;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBlogCategoryResponse;
import com.affiliate.service.dto.response.StoreBlogDetailResponse;
import com.affiliate.service.dto.response.StoreBlogSummary;
import com.affiliate.service.dto.response.StoreBlogTagResponse;
import com.affiliate.service.dto.response.StoreCategorySummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.dto.response.TagResponse;
import com.affiliate.service.entity.BlogArticle;
import com.affiliate.service.entity.BlogArticleStatus;
import com.affiliate.service.entity.BuyingGuideStatus;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.ComparisonStatus;
import com.affiliate.service.entity.Tag;
import com.affiliate.service.exception.BlogArticleNotFoundException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.exception.TagNotFoundException;
import com.affiliate.service.mapper.ProductMapper;
import com.affiliate.service.repository.BlogArticleRepository;
import com.affiliate.service.repository.BlogArticleRepository.TagArticleCountProjection;
import com.affiliate.service.repository.BlogArticleSpecification;
import com.affiliate.service.repository.BuyingGuideRepository;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.ComparisonRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.repository.TagRepository;
import com.affiliate.service.service.BlogFaqService;
import com.affiliate.service.service.BlogService;
import com.affiliate.service.service.StoreBlogService;
import com.affiliate.service.util.BlogSortResolver;
import com.affiliate.service.util.ReadingTimeCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Composes the public /store/blogs surface. Every method resolves the slug
 * through resolvePublishedArticle() first (or filters to PUBLISHED in bulk
 * queries), enforcing the same visibility rule as the rest of /store/** - a
 * draft/scheduled article is never reachable publicly. Blogs have no direct
 * relation to products/buying guides/comparisons, so "related products",
 * "related buying guides", and "related comparisons" are all derived from
 * the article's own category, mirroring the same category-overlap pattern
 * already used by StoreBuyingGuideServiceImpl/StoreComparisonServiceImpl.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreBlogServiceImpl implements StoreBlogService {

    private static final int RELATED_CATEGORY_LIMIT = 6;
    private static final int RELATED_TAG_LIMIT = 8;
    private static final int RELATED_PRODUCT_LIMIT = 8;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final BlogArticleRepository blogArticleRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ProductRepository productRepository;
    private final BuyingGuideRepository buyingGuideRepository;
    private final ComparisonRepository comparisonRepository;
    private final BlogFaqService blogFaqService;
    private final BlogService blogService;
    private final ProductMapper productMapper;

    @Override
    public List<BlogCategorySummary> getBlogCategories() {
        return blogService.getBlogCategories();
    }

    @Override
    public List<BlogTagSummary> getBlogTags() {
        return blogService.getBlogTags();
    }

    @Override
    public Page<StoreBlogSummary> search(String keyword, UUID categoryId, UUID tagId, String sort, int page, int size) {
        int resolvedPage = Math.max(page, 0);
        int resolvedSize = size > 0 ? Math.min(size, 100) : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(resolvedPage, resolvedSize, BlogSortResolver.resolve(sort));
        return findFiltered(keyword, categoryId, tagId, pageable).map(this::toSummary);
    }

    @Override
    public StoreBlogDetailResponse getDetail(String slug) {
        BlogArticle article = resolvePublishedArticle(slug);
        Category category = article.getCategory();

        return new StoreBlogDetailResponse(
                article.getId(),
                article.getTitle(),
                article.getSlug(),
                article.getExcerpt(),
                article.getContent(),
                article.getFeaturedImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                category != null ? category.getSlug() : null,
                authorName(article),
                tagResponses(article),
                blogFaqService.getByArticle(article.getId()),
                relatedProducts(category),
                relatedCategories(category),
                article.getPublishedAt(),
                article.getUpdatedAt(),
                ReadingTimeCalculator.calculateMinutes(article.getContent()),
                article.getViewCount()
        );
    }

    @Override
    public StoreBlogCategoryResponse getByCategory(String categorySlug, int page, int size) {
        Category category = resolveActiveCategory(categorySlug);
        int resolvedPage = Math.max(page, 0);
        int resolvedSize = size > 0 ? Math.min(size, 100) : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(resolvedPage, resolvedSize, BlogSortResolver.resolve("latest"));

        Page<StoreBlogSummary> blogs = findFiltered(null, category.getId(), null, pageable).map(this::toSummary);

        return new StoreBlogCategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getImageUrl(),
                blogs.getTotalElements(),
                blogs,
                relatedCategories(category)
        );
    }

    @Override
    public StoreBlogTagResponse getByTag(String tagSlug, int page, int size) {
        Tag tag = tagRepository.findBySlug(tagSlug).orElseThrow(() -> new TagNotFoundException(tagSlug));
        int resolvedPage = Math.max(page, 0);
        int resolvedSize = size > 0 ? Math.min(size, 100) : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(resolvedPage, resolvedSize, BlogSortResolver.resolve("latest"));

        Page<StoreBlogSummary> blogs = findFiltered(null, null, tag.getId(), pageable).map(this::toSummary);

        return new StoreBlogTagResponse(
                tag.getId(),
                tag.getName(),
                tag.getSlug(),
                tag.getDescription(),
                blogs.getTotalElements(),
                blogs,
                relatedTags(tag)
        );
    }

    @Override
    public List<StoreBlogSummary> getRelated(String slug, int limit) {
        BlogArticle article = resolvePublishedArticle(slug);
        if (article.getCategory() == null) {
            return List.of();
        }
        return blogArticleRepository
                .findByStatusAndCategoryIdAndIdNot(BlogArticleStatus.PUBLISHED, article.getCategory().getId(), article.getId())
                .stream()
                .limit(limit)
                .map(this::toSummary)
                .toList();
    }

    @Override
    public List<ProductResponse> getProducts(String slug, int limit) {
        BlogArticle article = resolvePublishedArticle(slug);
        Category category = article.getCategory();
        if (category == null) {
            return List.of();
        }
        return productRepository.findByCategoryIdAndActiveTrueAndPublishedTrue(category.getId()).stream()
                .limit(limit)
                .map(productMapper::toResponse)
                .toList();
    }

    @Override
    public List<StoreContentSummary> getBuyingGuides(String slug, int limit) {
        BlogArticle article = resolvePublishedArticle(slug);
        if (article.getCategory() == null) {
            return List.of();
        }
        return buyingGuideRepository
                .findByStatusAndCategoryIdOrderByPublishedAtDesc(BuyingGuideStatus.PUBLISHED, article.getCategory().getId(), PageRequest.of(0, limit))
                .stream()
                .map(guide -> new StoreContentSummary(
                        guide.getId(), guide.getTitle(), guide.getSlug(), guide.getExcerpt(), guide.getFeaturedImageUrl(), guide.getPublishedAt()))
                .toList();
    }

    @Override
    public List<StoreContentSummary> getComparisons(String slug, int limit) {
        BlogArticle article = resolvePublishedArticle(slug);
        if (article.getCategory() == null) {
            return List.of();
        }
        return comparisonRepository
                .findByStatusAndCategoryIdOrderByPublishedAtDesc(ComparisonStatus.PUBLISHED, article.getCategory().getId(), PageRequest.of(0, limit))
                .stream()
                .map(comparison -> new StoreContentSummary(
                        comparison.getId(), comparison.getTitle(), comparison.getSlug(), comparison.getExcerpt(),
                        comparison.getFeaturedImageUrl(), comparison.getPublishedAt()))
                .toList();
    }

    private Page<BlogArticle> findFiltered(String keyword, UUID categoryId, UUID tagId, Pageable pageable) {
        BlogArticleSearchRequest criteria =
                new BlogArticleSearchRequest(keyword, categoryId, tagId, null, BlogArticleStatus.PUBLISHED, null, null);
        return blogArticleRepository.findAll(BlogArticleSpecification.fromCriteria(criteria), pageable);
    }

    private List<TagResponse> tagResponses(BlogArticle article) {
        return article.getTags().stream()
                .map(tag -> new TagResponse(tag.getId(), tag.getName(), tag.getSlug(), tag.getDescription()))
                .sorted(Comparator.comparing(TagResponse::name))
                .toList();
    }

    private StoreBlogSummary toSummary(BlogArticle article) {
        Category category = article.getCategory();

        return new StoreBlogSummary(
                article.getId(),
                article.getTitle(),
                article.getSlug(),
                article.getExcerpt(),
                article.getFeaturedImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                category != null ? category.getSlug() : null,
                authorName(article),
                article.getPublishedAt(),
                article.getUpdatedAt(),
                ReadingTimeCalculator.calculateMinutes(article.getContent()),
                tagResponses(article),
                article.isFeatured()
        );
    }

    private List<ProductResponse> relatedProducts(Category category) {
        if (category == null) {
            return List.of();
        }
        return productRepository.findByCategoryIdAndActiveTrueAndPublishedTrue(category.getId()).stream()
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

    // Ranked by how often each tag co-occurs with this one on PUBLISHED
    // articles; the displayed count is still each tag's real, global
    // published-article count (via countGroupedByTag), not the co-occurrence
    // count, so the number shown always means what BlogTagSummary says it means.
    private List<BlogTagSummary> relatedTags(Tag tag) {
        BlogArticleSearchRequest criteria =
                new BlogArticleSearchRequest(null, null, tag.getId(), null, BlogArticleStatus.PUBLISHED, null, null);
        List<BlogArticle> articlesWithTag = blogArticleRepository.findAll(BlogArticleSpecification.fromCriteria(criteria));

        Map<UUID, Long> coOccurrence = articlesWithTag.stream()
                .flatMap(article -> article.getTags().stream())
                .filter(other -> !other.getId().equals(tag.getId()))
                .collect(Collectors.groupingBy(Tag::getId, Collectors.counting()));

        Map<UUID, TagArticleCountProjection> globalCounts = blogArticleRepository.countGroupedByTag(BlogArticleStatus.PUBLISHED).stream()
                .collect(Collectors.toMap(TagArticleCountProjection::getTagId, projection -> projection, (a, b) -> a));

        return coOccurrence.entrySet().stream()
                .sorted(Map.Entry.<UUID, Long>comparingByValue().reversed())
                .limit(RELATED_TAG_LIMIT)
                .map(entry -> globalCounts.get(entry.getKey()))
                .filter(Objects::nonNull)
                .map(projection -> new BlogTagSummary(
                        projection.getTagId(), projection.getTagName(), projection.getTagSlug(), projection.getArticleCount()))
                .toList();
    }

    private String authorName(BlogArticle article) {
        return article.getAuthor() != null ? article.getAuthor().getFirstName() + " " + article.getAuthor().getLastName() : null;
    }

    private Category resolveActiveCategory(String slug) {
        Category category = categoryRepository.findBySlug(slug).orElseThrow(() -> new CategoryNotFoundException(slug));
        if (!category.isActive()) {
            throw new CategoryNotFoundException(slug);
        }
        return category;
    }

    private BlogArticle resolvePublishedArticle(String slug) {
        BlogArticle article = blogArticleRepository.findBySlug(slug)
                .orElseThrow(() -> new BlogArticleNotFoundException(slug));
        if (article.getStatus() != BlogArticleStatus.PUBLISHED) {
            throw new BlogArticleNotFoundException(slug);
        }
        return article;
    }
}
