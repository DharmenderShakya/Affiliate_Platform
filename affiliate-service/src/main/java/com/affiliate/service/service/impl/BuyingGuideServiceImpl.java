package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.AiGenerateContentRequest;
import com.affiliate.service.dto.request.BuyingGuideFaqGenerationRequest;
import com.affiliate.service.dto.request.BuyingGuideFromAiRequest;
import com.affiliate.service.dto.request.BuyingGuideProductRankingRequest;
import com.affiliate.service.dto.request.BuyingGuideProductRequest;
import com.affiliate.service.dto.request.BuyingGuideRequest;
import com.affiliate.service.dto.request.BuyingGuideSchedulePublicationRequest;
import com.affiliate.service.dto.request.BuyingGuideSearchRequest;
import com.affiliate.service.dto.request.BuyingGuideSectionRequest;
import com.affiliate.service.dto.request.BuyingGuideSeoGenerationRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.BuyingGuideResponse;
import com.affiliate.service.dto.response.SchemaOrgArticleResponse;
import com.affiliate.service.dto.response.SchemaOrgAuthor;
import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationRequest;
import com.affiliate.service.entity.AiGenerationStatus;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideProduct;
import com.affiliate.service.entity.BuyingGuideSection;
import com.affiliate.service.entity.BuyingGuideStatus;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.Tag;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.AiGenerationNotCompletedException;
import com.affiliate.service.exception.AiGenerationRequestNotFoundException;
import com.affiliate.service.exception.BuyingGuideAlreadyExistsException;
import com.affiliate.service.exception.BuyingGuideNotFoundException;
import com.affiliate.service.exception.BuyingGuideProductNotFoundException;
import com.affiliate.service.exception.BuyingGuideSectionNotFoundException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.exception.DuplicateBuyingGuideProductException;
import com.affiliate.service.exception.InvalidAiGenerationContentTypeException;
import com.affiliate.service.exception.InvalidBuyingGuideStatusTransitionException;
import com.affiliate.service.exception.InvalidProductRankingException;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.exception.TagNotFoundException;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.BuyingGuideMapper;
import com.affiliate.service.repository.AiGenerationRequestRepository;
import com.affiliate.service.repository.BuyingGuideProductRepository;
import com.affiliate.service.repository.BuyingGuideRepository;
import com.affiliate.service.repository.BuyingGuideSectionRepository;
import com.affiliate.service.repository.BuyingGuideSpecification;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.repository.TagRepository;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.service.AiService;
import com.affiliate.service.service.BuyingGuideService;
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
public class BuyingGuideServiceImpl implements BuyingGuideService {

    private static final int SEO_PROMPT_CONTENT_LIMIT = 2000;

    private final BuyingGuideRepository buyingGuideRepository;
    private final BuyingGuideProductRepository buyingGuideProductRepository;
    private final BuyingGuideSectionRepository buyingGuideSectionRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final AiGenerationRequestRepository aiGenerationRequestRepository;
    private final AiService aiService;
    private final BuyingGuideMapper buyingGuideMapper;

    @Override
    public BuyingGuideResponse create(BuyingGuideRequest request, UUID authorUserId) {
        Category category = resolveCategory(request.categoryId());
        Set<Tag> tags = resolveTags(request.tagIds());
        User author = authorUserId != null ? findUserOrThrow(authorUserId) : null;
        String slug = resolveSlugForCreate(request.title(), request.slug());

        BuyingGuide guide = BuyingGuide.builder()
                .title(request.title().trim())
                .slug(slug)
                .excerpt(request.excerpt())
                .content(request.content())
                .featuredImageUrl(request.featuredImageUrl())
                .category(category)
                .author(author)
                .tags(tags)
                .status(BuyingGuideStatus.DRAFT)
                .featured(request.featured() != null ? request.featured() : false)
                .aiGenerated(false)
                .build();

        return toResponse(buyingGuideRepository.save(guide));
    }

    @Override
    public BuyingGuideResponse update(UUID id, BuyingGuideRequest request) {
        BuyingGuide guide = findGuideOrThrow(id);
        applyContentFields(guide, request);
        return toResponse(buyingGuideRepository.save(guide));
    }

    @Override
    public void delete(UUID id) {
        buyingGuideRepository.delete(findGuideOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BuyingGuideResponse getById(UUID id) {
        return toResponse(findGuideOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BuyingGuideResponse getBySlug(String slug) {
        BuyingGuide guide = buyingGuideRepository.findBySlug(slug)
                .orElseThrow(() -> new BuyingGuideNotFoundException(slug));
        return toResponse(guide);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BuyingGuideResponse> search(BuyingGuideSearchRequest criteria, Pageable pageable) {
        Specification<BuyingGuide> spec = BuyingGuideSpecification.fromCriteria(criteria);
        return buyingGuideRepository.findAll(spec, pageable).map(this::toResponse);
    }

    // Explicitly forces status back to DRAFT (e.g. pulling an in-review or
    // scheduled guide back for further edits), distinct from update() which
    // never touches workflow state.
    @Override
    public BuyingGuideResponse saveDraft(UUID id, BuyingGuideRequest request) {
        BuyingGuide guide = findGuideOrThrow(id);
        applyContentFields(guide, request);
        guide.setStatus(BuyingGuideStatus.DRAFT);
        guide.setScheduledPublishAt(null);
        return toResponse(buyingGuideRepository.save(guide));
    }

    @Override
    public BuyingGuideResponse submitForReview(UUID id) {
        BuyingGuide guide = findGuideOrThrow(id);

        if (guide.getStatus() != BuyingGuideStatus.DRAFT) {
            throw new InvalidBuyingGuideStatusTransitionException(id, guide.getStatus(), BuyingGuideStatus.IN_REVIEW);
        }

        guide.setStatus(BuyingGuideStatus.IN_REVIEW);
        return toResponse(buyingGuideRepository.save(guide));
    }

    @Override
    public BuyingGuideResponse publish(UUID id) {
        BuyingGuide guide = findGuideOrThrow(id);

        if (guide.getStatus() == BuyingGuideStatus.PUBLISHED) {
            throw new InvalidBuyingGuideStatusTransitionException(id, guide.getStatus(), BuyingGuideStatus.PUBLISHED);
        }

        guide.setStatus(BuyingGuideStatus.PUBLISHED);
        guide.setPublishedAt(Instant.now());
        guide.setScheduledPublishAt(null);

        return toResponse(buyingGuideRepository.save(guide));
    }

    @Override
    public BuyingGuideResponse schedulePublication(UUID id, BuyingGuideSchedulePublicationRequest request) {
        BuyingGuide guide = findGuideOrThrow(id);

        if (guide.getStatus() == BuyingGuideStatus.PUBLISHED) {
            throw new InvalidBuyingGuideStatusTransitionException(id, guide.getStatus(), BuyingGuideStatus.SCHEDULED);
        }

        guide.setStatus(BuyingGuideStatus.SCHEDULED);
        guide.setScheduledPublishAt(request.scheduledPublishAt());

        return toResponse(buyingGuideRepository.save(guide));
    }

    // Runs every minute; flips any SCHEDULED guide whose target time has
    // arrived over to PUBLISHED - mirrors BlogServiceImpl's scheduler.
    @Scheduled(fixedDelay = 60000)
    @Override
    public void publishDueScheduledGuides() {
        List<BuyingGuide> dueGuides = buyingGuideRepository
                .findByStatusAndScheduledPublishAtLessThanEqual(BuyingGuideStatus.SCHEDULED, Instant.now());

        for (BuyingGuide guide : dueGuides) {
            guide.setStatus(BuyingGuideStatus.PUBLISHED);
            guide.setPublishedAt(Instant.now());
            guide.setScheduledPublishAt(null);
        }
        buyingGuideRepository.saveAll(dueGuides);
    }

    @Override
    public BuyingGuideResponse addProduct(UUID guideId, BuyingGuideProductRequest request) {
        BuyingGuide guide = findGuideOrThrow(guideId);
        Product product = findProductOrThrow(request.productId());

        if (buyingGuideProductRepository.existsByBuyingGuideIdAndProductId(guideId, request.productId())) {
            throw new DuplicateBuyingGuideProductException(guideId, request.productId());
        }

        BuyingGuideProduct item = BuyingGuideProduct.builder()
                .buyingGuide(guide)
                .product(product)
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .recommendationLabel(request.recommendationLabel())
                .note(request.note())
                .badge(request.badge())
                .editorScore(request.editorScore())
                .bestFor(request.bestFor())
                .keyFeature(request.keyFeature())
                .build();
        buyingGuideProductRepository.save(item);

        return toResponse(guide);
    }

    @Override
    public BuyingGuideResponse updateProduct(UUID guideId, UUID itemId, BuyingGuideProductRequest request) {
        BuyingGuide guide = findGuideOrThrow(guideId);
        BuyingGuideProduct item = findGuideProductOrThrow(guideId, itemId);

        if (!item.getProduct().getId().equals(request.productId())) {
            if (buyingGuideProductRepository.existsByBuyingGuideIdAndProductId(guideId, request.productId())) {
                throw new DuplicateBuyingGuideProductException(guideId, request.productId());
            }
            item.setProduct(findProductOrThrow(request.productId()));
        }

        if (request.displayOrder() != null) {
            item.setDisplayOrder(request.displayOrder());
        }
        item.setRecommendationLabel(request.recommendationLabel());
        item.setNote(request.note());
        item.setBadge(request.badge());
        item.setEditorScore(request.editorScore());
        item.setBestFor(request.bestFor());
        item.setKeyFeature(request.keyFeature());
        buyingGuideProductRepository.save(item);

        return toResponse(guide);
    }

    @Override
    public BuyingGuideResponse removeProduct(UUID guideId, UUID itemId) {
        BuyingGuide guide = findGuideOrThrow(guideId);
        BuyingGuideProduct item = findGuideProductOrThrow(guideId, itemId);

        buyingGuideProductRepository.delete(item);
        return toResponse(guide);
    }

    // Bulk re-rank: the caller submits the full desired order as a list of
    // existing recommendation ids. Anything other than an exact permutation
    // of the guide's current recommendations is rejected, rather than
    // silently partially applied.
    @Override
    public BuyingGuideResponse reorderProducts(UUID guideId, BuyingGuideProductRankingRequest request) {
        BuyingGuide guide = findGuideOrThrow(guideId);
        List<BuyingGuideProduct> currentItems = buyingGuideProductRepository.findByBuyingGuideIdOrderByDisplayOrderAsc(guideId);

        Map<UUID, BuyingGuideProduct> byId = currentItems.stream()
                .collect(Collectors.toMap(BuyingGuideProduct::getId, item -> item));

        List<UUID> orderedItemIds = request.orderedItemIds();
        boolean isExactPermutation = orderedItemIds.size() == currentItems.size()
                && new HashSet<>(orderedItemIds).size() == orderedItemIds.size()
                && byId.keySet().containsAll(orderedItemIds);

        if (!isExactPermutation) {
            throw new InvalidProductRankingException(guideId);
        }

        int order = 0;
        for (UUID itemId : orderedItemIds) {
            BuyingGuideProduct item = byId.get(itemId);
            item.setDisplayOrder(order++);
            buyingGuideProductRepository.save(item);
        }

        return toResponse(guide);
    }

    @Override
    public BuyingGuideResponse addSection(UUID guideId, BuyingGuideSectionRequest request) {
        BuyingGuide guide = findGuideOrThrow(guideId);

        BuyingGuideSection section = BuyingGuideSection.builder()
                .buyingGuide(guide)
                .title(request.title().trim())
                .content(request.content())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();
        buyingGuideSectionRepository.save(section);

        return toResponse(guide);
    }

    @Override
    public BuyingGuideResponse updateSection(UUID guideId, UUID sectionId, BuyingGuideSectionRequest request) {
        BuyingGuide guide = findGuideOrThrow(guideId);
        BuyingGuideSection section = findGuideSectionOrThrow(guideId, sectionId);

        section.setTitle(request.title().trim());
        section.setContent(request.content());
        if (request.displayOrder() != null) {
            section.setDisplayOrder(request.displayOrder());
        }
        buyingGuideSectionRepository.save(section);

        return toResponse(guide);
    }

    @Override
    public BuyingGuideResponse removeSection(UUID guideId, UUID sectionId) {
        BuyingGuide guide = findGuideOrThrow(guideId);
        BuyingGuideSection section = findGuideSectionOrThrow(guideId, sectionId);

        buyingGuideSectionRepository.delete(section);
        return toResponse(guide);
    }

    // Closes the AI integration loop: turns a completed BUYING_GUIDE
    // generation into a real, editable draft guide, and links the
    // generation record back to the guide it produced.
    @Override
    public BuyingGuideResponse createFromAiGeneration(BuyingGuideFromAiRequest request, UUID authorUserId) {
        AiGenerationRequest generation = aiGenerationRequestRepository.findById(request.generationRequestId())
                .orElseThrow(() -> new AiGenerationRequestNotFoundException(request.generationRequestId()));

        if (generation.getContentType() != AiContentType.BUYING_GUIDE) {
            throw new InvalidAiGenerationContentTypeException(
                    generation.getId(), generation.getContentType(), AiContentType.BUYING_GUIDE);
        }
        if (generation.getStatus() != AiGenerationStatus.COMPLETED) {
            throw new AiGenerationNotCompletedException(generation.getId(), generation.getStatus());
        }

        Category category = resolveCategory(request.categoryId());
        Set<Tag> tags = resolveTags(request.tagIds());
        User author = authorUserId != null ? findUserOrThrow(authorUserId) : null;
        String slug = resolveSlugForCreate(request.title(), request.slug());

        BuyingGuide guide = BuyingGuide.builder()
                .title(request.title().trim())
                .slug(slug)
                .excerpt(request.excerpt())
                .content(generation.getGeneratedContent())
                .category(category)
                .author(author)
                .tags(tags)
                .status(BuyingGuideStatus.DRAFT)
                .featured(request.featured() != null ? request.featured() : false)
                .aiGenerated(true)
                .build();

        BuyingGuide saved = buyingGuideRepository.save(guide);

        generation.setReferenceId(saved.getId());
        aiGenerationRequestRepository.save(generation);

        return toResponse(saved);
    }

    // Delegates entirely to the existing AI infrastructure - only the prompt
    // construction is buying-guide-specific. Nothing is persisted onto
    // BuyingGuide: SEO fields are intentionally not part of this entity.
    @Override
    public AiGenerationRequestResponse generateSeoMetadata(UUID guideId, BuyingGuideSeoGenerationRequest request,
                                                            UUID requestedByUserId) {
        BuyingGuide guide = findGuideOrThrow(guideId);
        String prompt = buildSeoPrompt(guide);
        UUID aiProviderId = request != null ? request.aiProviderId() : null;

        AiGenerateContentRequest generateRequest =
                new AiGenerateContentRequest(AiContentType.SEO_META, guideId, prompt, aiProviderId);
        return aiService.generateContent(generateRequest, requestedByUserId);
    }

    @Override
    public AiGenerationRequestResponse generateFaq(UUID guideId, BuyingGuideFaqGenerationRequest request,
                                                    UUID requestedByUserId) {
        BuyingGuide guide = findGuideOrThrow(guideId);
        String prompt = buildFaqPrompt(guide);
        UUID aiProviderId = request != null ? request.aiProviderId() : null;

        AiGenerateContentRequest generateRequest =
                new AiGenerateContentRequest(AiContentType.FAQ, guideId, prompt, aiProviderId);
        return aiService.generateContent(generateRequest, requestedByUserId);
    }

    // Deterministic, not AI: valid JSON-LD needs to be reliably correct, and
    // every field here is already a direct property of the guide.
    @Override
    @Transactional(readOnly = true)
    public SchemaOrgArticleResponse generateArticleSchema(UUID guideId) {
        BuyingGuide guide = findGuideOrThrow(guideId);

        String description = guide.getExcerpt() != null && !guide.getExcerpt().isBlank()
                ? guide.getExcerpt()
                : truncate(guide.getContent(), 300);

        SchemaOrgAuthor author = guide.getAuthor() != null
                ? new SchemaOrgAuthor("Person", guide.getAuthor().getFirstName() + " " + guide.getAuthor().getLastName())
                : null;

        return new SchemaOrgArticleResponse(
                "https://schema.org",
                "Article",
                guide.getTitle(),
                description,
                guide.getFeaturedImageUrl(),
                author,
                guide.getPublishedAt() != null ? guide.getPublishedAt().toString() : null,
                guide.getUpdatedAt() != null ? guide.getUpdatedAt().toString() : null
        );
    }

    // Algorithmic relatedness (no manually-curated link table): same category
    // scores 2, each shared tag scores 1, ranked descending with recency as a
    // tiebreaker - mirrors BlogServiceImpl.getRelatedArticles.
    @Override
    @Transactional(readOnly = true)
    public List<BuyingGuideResponse> getRelatedGuides(UUID guideId, int limit) {
        BuyingGuide source = findGuideOrThrow(guideId);
        Set<UUID> sourceTagIds = source.getTags().stream().map(Tag::getId).collect(Collectors.toSet());

        Map<UUID, BuyingGuide> candidates = new LinkedHashMap<>();
        if (source.getCategory() != null) {
            buyingGuideRepository
                    .findByStatusAndCategoryIdAndIdNot(BuyingGuideStatus.PUBLISHED, source.getCategory().getId(), guideId)
                    .forEach(g -> candidates.put(g.getId(), g));
        }
        for (UUID tagId : sourceTagIds) {
            buyingGuideRepository.findByStatusAndTagsIdAndIdNot(BuyingGuideStatus.PUBLISHED, tagId, guideId)
                    .forEach(g -> candidates.put(g.getId(), g));
        }

        Comparator<BuyingGuide> byScoreThenRecency = Comparator
                .comparingInt((BuyingGuide g) -> relatedScore(source, sourceTagIds, g))
                .reversed()
                .thenComparing(BuyingGuide::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder()));

        return candidates.values().stream()
                .sorted(byScoreThenRecency)
                .limit(limit)
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BuyingGuideResponse> getPopularGuides(Pageable pageable) {
        return buyingGuideRepository.findByStatusOrderByViewCountDesc(BuyingGuideStatus.PUBLISHED, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BuyingGuideResponse> getFeaturedGuides(Pageable pageable) {
        return buyingGuideRepository.findByStatusAndFeaturedTrueOrderByPublishedAtDesc(BuyingGuideStatus.PUBLISHED, pageable)
                .map(this::toResponse);
    }

    // Deliberately not a side effect of getById/getBySlug (those stay pure
    // reads) - the caller records a view explicitly once content is actually consumed.
    @Override
    public void recordView(UUID guideId) {
        BuyingGuide guide = findGuideOrThrow(guideId);
        guide.setViewCount(guide.getViewCount() + 1);
        buyingGuideRepository.save(guide);
    }

    private int relatedScore(BuyingGuide source, Set<UUID> sourceTagIds, BuyingGuide candidate) {
        int score = 0;
        if (source.getCategory() != null && candidate.getCategory() != null
                && source.getCategory().getId().equals(candidate.getCategory().getId())) {
            score += 2;
        }
        score += (int) candidate.getTags().stream().filter(t -> sourceTagIds.contains(t.getId())).count();
        return score;
    }

    private String buildSeoPrompt(BuyingGuide guide) {
        String truncatedContent = truncate(guide.getContent(), SEO_PROMPT_CONTENT_LIMIT);

        return """
                Generate SEO metadata (a meta title under 60 characters and a meta description under 155 \
                characters) for the following buying guide.

                Title: %s
                Excerpt: %s
                Content: %s
                """.formatted(
                guide.getTitle(),
                guide.getExcerpt() != null ? guide.getExcerpt() : "",
                truncatedContent != null ? truncatedContent : "");
    }

    private String buildFaqPrompt(BuyingGuide guide) {
        String truncatedContent = truncate(guide.getContent(), SEO_PROMPT_CONTENT_LIMIT);

        return """
                Generate a list of 5-8 frequently asked questions, with concise answers, that readers of the \
                following buying guide would likely have.

                Title: %s
                Excerpt: %s
                Content: %s
                """.formatted(
                guide.getTitle(),
                guide.getExcerpt() != null ? guide.getExcerpt() : "",
                truncatedContent != null ? truncatedContent : "");
    }

    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    private BuyingGuideResponse toResponse(BuyingGuide guide) {
        List<BuyingGuideProduct> products =
                buyingGuideProductRepository.findByBuyingGuideIdOrderByDisplayOrderAsc(guide.getId());
        List<BuyingGuideSection> sections =
                buyingGuideSectionRepository.findByBuyingGuideIdOrderByDisplayOrderAsc(guide.getId());
        return buyingGuideMapper.toResponse(guide, products, sections);
    }

    private void applyContentFields(BuyingGuide guide, BuyingGuideRequest request) {
        guide.setCategory(resolveCategory(request.categoryId()));
        guide.setTags(resolveTags(request.tagIds()));
        guide.setSlug(resolveSlugForUpdate(guide, request));
        guide.setTitle(request.title().trim());
        guide.setExcerpt(request.excerpt());
        guide.setContent(request.content());
        guide.setFeaturedImageUrl(request.featuredImageUrl());
        if (request.featured() != null) {
            guide.setFeatured(request.featured());
        }
    }

    private BuyingGuide findGuideOrThrow(UUID id) {
        return buyingGuideRepository.findById(id)
                .orElseThrow(() -> new BuyingGuideNotFoundException(id));
    }

    private BuyingGuideProduct findGuideProductOrThrow(UUID guideId, UUID itemId) {
        BuyingGuideProduct item = buyingGuideProductRepository.findById(itemId)
                .orElseThrow(() -> new BuyingGuideProductNotFoundException(itemId));
        if (!item.getBuyingGuide().getId().equals(guideId)) {
            throw new BuyingGuideProductNotFoundException(itemId);
        }
        return item;
    }

    private BuyingGuideSection findGuideSectionOrThrow(UUID guideId, UUID sectionId) {
        BuyingGuideSection section = buyingGuideSectionRepository.findById(sectionId)
                .orElseThrow(() -> new BuyingGuideSectionNotFoundException(sectionId));
        if (!section.getBuyingGuide().getId().equals(guideId)) {
            throw new BuyingGuideSectionNotFoundException(sectionId);
        }
        return section;
    }

    private Category resolveCategory(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }

    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Set<Tag> resolveTags(List<UUID> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }
        return tagIds.stream()
                .map(tagId -> tagRepository.findById(tagId).orElseThrow(() -> new TagNotFoundException(tagId)))
                .collect(Collectors.toSet());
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

        if (buyingGuideRepository.existsBySlug(base)) {
            throw new BuyingGuideAlreadyExistsException(base);
        }
        return base;
    }

    private String resolveSlugForUpdate(BuyingGuide guide, BuyingGuideRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.title() : request.slug());

        if (base.equals(guide.getSlug())) {
            return base;
        }

        if (autoGenerate) {
            return generateUniqueSlug(base, guide.getId());
        }

        if (buyingGuideRepository.existsBySlug(base)) {
            throw new BuyingGuideAlreadyExistsException(base);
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
        return buyingGuideRepository.findBySlug(slug)
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .isPresent();
    }
}
