package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.AiGenerateContentRequest;
import com.affiliate.service.dto.request.BlogArticleFromAiRequest;
import com.affiliate.service.dto.request.BlogArticleRequest;
import com.affiliate.service.dto.request.BlogArticleSearchRequest;
import com.affiliate.service.dto.request.BlogSchedulePublicationRequest;
import com.affiliate.service.dto.request.BlogSeoGenerationRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.BlogArticleResponse;
import com.affiliate.service.dto.response.BlogCategorySummary;
import com.affiliate.service.dto.response.BlogTagSummary;
import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationRequest;
import com.affiliate.service.entity.AiGenerationStatus;
import com.affiliate.service.entity.BlogArticle;
import com.affiliate.service.entity.BlogArticleStatus;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Tag;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.AiGenerationNotCompletedException;
import com.affiliate.service.exception.AiGenerationRequestNotFoundException;
import com.affiliate.service.exception.BlogArticleAlreadyExistsException;
import com.affiliate.service.exception.BlogArticleNotFoundException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.exception.InvalidAiGenerationContentTypeException;
import com.affiliate.service.exception.InvalidBlogStatusTransitionException;
import com.affiliate.service.exception.TagNotFoundException;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.BlogArticleMapper;
import com.affiliate.service.repository.AiGenerationRequestRepository;
import com.affiliate.service.repository.BlogArticleRepository;
import com.affiliate.service.repository.BlogArticleSpecification;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.TagRepository;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.service.AiService;
import com.affiliate.service.service.BlogService;
import com.affiliate.service.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BlogServiceImpl implements BlogService {

    private static final int SEO_PROMPT_CONTENT_LIMIT = 2000;

    private final BlogArticleRepository blogArticleRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final AiGenerationRequestRepository aiGenerationRequestRepository;
    private final AiService aiService;
    private final BlogArticleMapper blogArticleMapper;

    @Override
    public BlogArticleResponse create(BlogArticleRequest request, UUID authorUserId) {
        Category category = resolveCategory(request.categoryId());
        Set<Tag> tags = resolveTags(request.tagIds());
        User author = authorUserId != null ? findUserOrThrow(authorUserId) : null;
        String slug = resolveSlugForCreate(request.title(), request.slug());

        BlogArticle article = BlogArticle.builder()
                .title(request.title().trim())
                .slug(slug)
                .excerpt(request.excerpt())
                .content(request.content())
                .featuredImageUrl(request.featuredImageUrl())
                .category(category)
                .author(author)
                .tags(tags)
                .status(BlogArticleStatus.DRAFT)
                .featured(request.featured() != null ? request.featured() : false)
                .aiGenerated(false)
                .build();

        return blogArticleMapper.toResponse(blogArticleRepository.save(article));
    }

    @Override
    public BlogArticleResponse update(UUID id, BlogArticleRequest request) {
        BlogArticle article = findArticleOrThrow(id);
        applyContentFields(article, request);
        return blogArticleMapper.toResponse(blogArticleRepository.save(article));
    }

    @Override
    public void delete(UUID id) {
        blogArticleRepository.delete(findArticleOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BlogArticleResponse getById(UUID id) {
        return blogArticleMapper.toResponse(findArticleOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BlogArticleResponse getBySlug(String slug) {
        BlogArticle article = blogArticleRepository.findBySlug(slug)
                .orElseThrow(() -> new BlogArticleNotFoundException(slug));
        return blogArticleMapper.toResponse(article);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BlogArticleResponse> search(BlogArticleSearchRequest criteria, Pageable pageable) {
        Specification<BlogArticle> spec = BlogArticleSpecification.fromCriteria(criteria);
        return blogArticleRepository.findAll(spec, pageable).map(blogArticleMapper::toResponse);
    }

    // Explicitly forces status back to DRAFT (e.g. pulling an in-review or
    // scheduled article back for further edits), distinct from update() which
    // never touches workflow state.
    @Override
    public BlogArticleResponse saveDraft(UUID id, BlogArticleRequest request) {
        BlogArticle article = findArticleOrThrow(id);
        applyContentFields(article, request);
        article.setStatus(BlogArticleStatus.DRAFT);
        article.setScheduledPublishAt(null);
        return blogArticleMapper.toResponse(blogArticleRepository.save(article));
    }

    @Override
    public BlogArticleResponse submitForReview(UUID id) {
        BlogArticle article = findArticleOrThrow(id);

        if (article.getStatus() != BlogArticleStatus.DRAFT) {
            throw new InvalidBlogStatusTransitionException(id, article.getStatus(), BlogArticleStatus.IN_REVIEW);
        }

        article.setStatus(BlogArticleStatus.IN_REVIEW);
        return blogArticleMapper.toResponse(blogArticleRepository.save(article));
    }

    @Override
    public BlogArticleResponse publish(UUID id) {
        BlogArticle article = findArticleOrThrow(id);

        if (article.getStatus() == BlogArticleStatus.PUBLISHED) {
            throw new InvalidBlogStatusTransitionException(id, article.getStatus(), BlogArticleStatus.PUBLISHED);
        }

        article.setStatus(BlogArticleStatus.PUBLISHED);
        article.setPublishedAt(Instant.now());
        article.setScheduledPublishAt(null);

        return blogArticleMapper.toResponse(blogArticleRepository.save(article));
    }

    @Override
    public BlogArticleResponse schedulePublication(UUID id, BlogSchedulePublicationRequest request) {
        BlogArticle article = findArticleOrThrow(id);

        if (article.getStatus() == BlogArticleStatus.PUBLISHED) {
            throw new InvalidBlogStatusTransitionException(id, article.getStatus(), BlogArticleStatus.SCHEDULED);
        }

        article.setStatus(BlogArticleStatus.SCHEDULED);
        article.setScheduledPublishAt(request.scheduledPublishAt());

        return blogArticleMapper.toResponse(blogArticleRepository.save(article));
    }

    // Runs every minute; flips any SCHEDULED article whose target time has
    // arrived over to PUBLISHED. This is what actually makes "Schedule
    // Publication" a working feature rather than just stored data.
    @Scheduled(fixedDelay = 60000)
    @Override
    public void publishDueScheduledArticles() {
        List<BlogArticle> dueArticles = blogArticleRepository
                .findByStatusAndScheduledPublishAtLessThanEqual(BlogArticleStatus.SCHEDULED, Instant.now());

        for (BlogArticle article : dueArticles) {
            article.setStatus(BlogArticleStatus.PUBLISHED);
            article.setPublishedAt(Instant.now());
            article.setScheduledPublishAt(null);
        }
        blogArticleRepository.saveAll(dueArticles);
    }

    // Blog-specific usage views over the existing (already fully CRUD-able)
    // Category taxonomy - not a duplicate of CategoryService.
    @Override
    @Transactional(readOnly = true)
    public List<BlogCategorySummary> getBlogCategories() {
        return blogArticleRepository.countGroupedByCategory(BlogArticleStatus.PUBLISHED).stream()
                .map(p -> new BlogCategorySummary(p.getCategoryId(), p.getCategoryName(), p.getCategorySlug(), p.getArticleCount()))
                .toList();
    }

    // Blog-specific usage views over the existing (already fully CRUD-able)
    // Tag taxonomy - not a duplicate of TagService.
    @Override
    @Transactional(readOnly = true)
    public List<BlogTagSummary> getBlogTags() {
        return blogArticleRepository.countGroupedByTag(BlogArticleStatus.PUBLISHED).stream()
                .map(p -> new BlogTagSummary(p.getTagId(), p.getTagName(), p.getTagSlug(), p.getArticleCount()))
                .toList();
    }

    @Override
    public BlogArticleResponse assignTag(UUID articleId, UUID tagId) {
        BlogArticle article = findArticleOrThrow(articleId);
        article.addTag(findTagOrThrow(tagId));
        return blogArticleMapper.toResponse(blogArticleRepository.save(article));
    }

    @Override
    public BlogArticleResponse removeTag(UUID articleId, UUID tagId) {
        BlogArticle article = findArticleOrThrow(articleId);
        article.removeTag(findTagOrThrow(tagId));
        return blogArticleMapper.toResponse(blogArticleRepository.save(article));
    }

    // Algorithmic relatedness (no manually-curated link table, unlike
    // Product's related/cross-sell/up-sell): same category scores 2, each
    // shared tag scores 1, ranked descending with recency as a tiebreaker.
    @Override
    @Transactional(readOnly = true)
    public List<BlogArticleResponse> getRelatedArticles(UUID articleId, int limit) {
        BlogArticle source = findArticleOrThrow(articleId);
        Set<UUID> sourceTagIds = source.getTags().stream().map(Tag::getId).collect(Collectors.toSet());

        Map<UUID, BlogArticle> candidates = new LinkedHashMap<>();
        if (source.getCategory() != null) {
            blogArticleRepository
                    .findByStatusAndCategoryIdAndIdNot(BlogArticleStatus.PUBLISHED, source.getCategory().getId(), articleId)
                    .forEach(a -> candidates.put(a.getId(), a));
        }
        for (UUID tagId : sourceTagIds) {
            blogArticleRepository.findByStatusAndTagsIdAndIdNot(BlogArticleStatus.PUBLISHED, tagId, articleId)
                    .forEach(a -> candidates.put(a.getId(), a));
        }

        Comparator<BlogArticle> byScoreThenRecency = Comparator
                .comparingInt((BlogArticle a) -> relatedScore(source, sourceTagIds, a))
                .reversed()
                .thenComparing(BlogArticle::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder()));

        return candidates.values().stream()
                .sorted(byScoreThenRecency)
                .limit(limit)
                .map(blogArticleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BlogArticleResponse> getPopularArticles(Pageable pageable) {
        return blogArticleRepository.findByStatusOrderByViewCountDesc(BlogArticleStatus.PUBLISHED, pageable)
                .map(blogArticleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BlogArticleResponse> getFeaturedArticles(Pageable pageable) {
        return blogArticleRepository.findByStatusAndFeaturedTrueOrderByPublishedAtDesc(BlogArticleStatus.PUBLISHED, pageable)
                .map(blogArticleMapper::toResponse);
    }

    // Deliberately not a side effect of getById/getBySlug (those stay pure
    // reads) - the caller records a view explicitly once content is actually consumed.
    @Override
    public void recordView(UUID articleId) {
        BlogArticle article = findArticleOrThrow(articleId);
        article.setViewCount(article.getViewCount() + 1);
        blogArticleRepository.save(article);
    }

    // Delegates entirely to the existing AI infrastructure (Strategy Pattern,
    // tracking, retry) - only the prompt construction is blog-specific.
    // Nothing is persisted onto BlogArticle: SEO fields are intentionally not
    // part of this entity, to avoid preempting the dedicated SEO module.
    @Override
    public AiGenerationRequestResponse generateSeoMetadata(UUID articleId, BlogSeoGenerationRequest request,
                                                             UUID requestedByUserId) {
        BlogArticle article = findArticleOrThrow(articleId);
        String prompt = buildSeoPrompt(article);
        UUID aiProviderId = request != null ? request.aiProviderId() : null;

        AiGenerateContentRequest generateRequest =
                new AiGenerateContentRequest(AiContentType.SEO_META, articleId, prompt, aiProviderId);
        return aiService.generateContent(generateRequest, requestedByUserId);
    }

    // Closes the AI integration loop: turns a completed BLOG_ARTICLE
    // generation into a real, editable draft article, and links the
    // generation record back to the article it produced.
    @Override
    public BlogArticleResponse createFromAiGeneration(BlogArticleFromAiRequest request, UUID authorUserId) {
        AiGenerationRequest generation = aiGenerationRequestRepository.findById(request.generationRequestId())
                .orElseThrow(() -> new AiGenerationRequestNotFoundException(request.generationRequestId()));

        if (generation.getContentType() != AiContentType.BLOG_ARTICLE) {
            throw new InvalidAiGenerationContentTypeException(
                    generation.getId(), generation.getContentType(), AiContentType.BLOG_ARTICLE);
        }
        if (generation.getStatus() != AiGenerationStatus.COMPLETED) {
            throw new AiGenerationNotCompletedException(generation.getId(), generation.getStatus());
        }

        Category category = resolveCategory(request.categoryId());
        Set<Tag> tags = resolveTags(request.tagIds());
        User author = authorUserId != null ? findUserOrThrow(authorUserId) : null;
        String slug = resolveSlugForCreate(request.title(), request.slug());

        BlogArticle article = BlogArticle.builder()
                .title(request.title().trim())
                .slug(slug)
                .excerpt(request.excerpt())
                .content(generation.getGeneratedContent())
                .category(category)
                .author(author)
                .tags(tags)
                .status(BlogArticleStatus.DRAFT)
                .featured(request.featured() != null ? request.featured() : false)
                .aiGenerated(true)
                .build();

        BlogArticle saved = blogArticleRepository.save(article);

        generation.setReferenceId(saved.getId());
        aiGenerationRequestRepository.save(generation);

        return blogArticleMapper.toResponse(saved);
    }

    private int relatedScore(BlogArticle source, Set<UUID> sourceTagIds, BlogArticle candidate) {
        int score = 0;
        if (source.getCategory() != null && candidate.getCategory() != null
                && source.getCategory().getId().equals(candidate.getCategory().getId())) {
            score += 2;
        }
        score += (int) candidate.getTags().stream().filter(t -> sourceTagIds.contains(t.getId())).count();
        return score;
    }

    private String buildSeoPrompt(BlogArticle article) {
        String content = article.getContent();
        String truncatedContent = content != null && content.length() > SEO_PROMPT_CONTENT_LIMIT
                ? content.substring(0, SEO_PROMPT_CONTENT_LIMIT) + "..."
                : content;

        return """
                Generate SEO metadata (a meta title under 60 characters and a meta description under 155 \
                characters) for the following blog article.

                Title: %s
                Excerpt: %s
                Content: %s
                """.formatted(
                article.getTitle(),
                article.getExcerpt() != null ? article.getExcerpt() : "",
                truncatedContent != null ? truncatedContent : "");
    }

    private void applyContentFields(BlogArticle article, BlogArticleRequest request) {
        article.setCategory(resolveCategory(request.categoryId()));
        article.setTags(resolveTags(request.tagIds()));
        article.setSlug(resolveSlugForUpdate(article, request));
        article.setTitle(request.title().trim());
        article.setExcerpt(request.excerpt());
        article.setContent(request.content());
        article.setFeaturedImageUrl(request.featuredImageUrl());
        if (request.featured() != null) {
            article.setFeatured(request.featured());
        }
    }

    private BlogArticle findArticleOrThrow(UUID id) {
        return blogArticleRepository.findById(id)
                .orElseThrow(() -> new BlogArticleNotFoundException(id));
    }

    private Category resolveCategory(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }

    private Set<Tag> resolveTags(List<UUID> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }
        return tagIds.stream()
                .map(this::findTagOrThrow)
                .collect(Collectors.toSet());
    }

    private Tag findTagOrThrow(UUID tagId) {
        return tagRepository.findById(tagId)
                .orElseThrow(() -> new TagNotFoundException(tagId));
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private String resolveSlugForCreate(String title, String slugOverride) {
        boolean autoGenerate = slugOverride == null || slugOverride.isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? title : slugOverride);

        if (autoGenerate) {
            return generateUniqueSlug(base, null);
        }

        if (blogArticleRepository.existsBySlug(base)) {
            throw new BlogArticleAlreadyExistsException(base);
        }
        return base;
    }

    private String resolveSlugForUpdate(BlogArticle article, BlogArticleRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.title() : request.slug());

        if (base.equals(article.getSlug())) {
            return base;
        }

        if (autoGenerate) {
            return generateUniqueSlug(base, article.getId());
        }

        if (blogArticleRepository.existsBySlug(base)) {
            throw new BlogArticleAlreadyExistsException(base);
        }
        return base;
    }

    private String generateUniqueSlug(String base, UUID excludingId) {
        String candidate = base;
        int suffix = 2;
        while (isSlugTaken(candidate, excludingId)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private boolean isSlugTaken(String slug, UUID excludingId) {
        return blogArticleRepository.findBySlug(slug)
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .isPresent();
    }
}
