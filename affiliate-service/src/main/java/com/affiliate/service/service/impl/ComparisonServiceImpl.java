package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.AiGenerateContentRequest;
import com.affiliate.service.dto.request.ComparisonFaqGenerationRequest;
import com.affiliate.service.dto.request.ComparisonFromAiRequest;
import com.affiliate.service.dto.request.ComparisonProductRequest;
import com.affiliate.service.dto.request.ComparisonProsConsGenerationRequest;
import com.affiliate.service.dto.request.ComparisonRequest;
import com.affiliate.service.dto.request.ComparisonSchedulePublicationRequest;
import com.affiliate.service.dto.request.ComparisonSearchRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.ComparisonResponse;
import com.affiliate.service.dto.response.ComparisonWinnerResponse;
import com.affiliate.service.dto.response.SchemaOrgComparisonListItem;
import com.affiliate.service.dto.response.SchemaOrgComparisonProduct;
import com.affiliate.service.dto.response.SchemaOrgComparisonResponse;
import com.affiliate.service.dto.response.SchemaOrgOffer;
import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationRequest;
import com.affiliate.service.entity.AiGenerationStatus;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonAttribute;
import com.affiliate.service.entity.ComparisonAttributeValue;
import com.affiliate.service.entity.ComparisonProduct;
import com.affiliate.service.entity.ComparisonStatus;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.ProductAttribute;
import com.affiliate.service.entity.ProductSpecification;
import com.affiliate.service.entity.Tag;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.AiGenerationNotCompletedException;
import com.affiliate.service.exception.AiGenerationRequestNotFoundException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.exception.ComparisonAlreadyExistsException;
import com.affiliate.service.exception.ComparisonNotFoundException;
import com.affiliate.service.exception.ComparisonProductNotFoundException;
import com.affiliate.service.exception.DuplicateComparisonProductException;
import com.affiliate.service.exception.InvalidAiGenerationContentTypeException;
import com.affiliate.service.exception.InvalidComparisonStatusTransitionException;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.exception.TagNotFoundException;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.ComparisonMapper;
import com.affiliate.service.repository.AiGenerationRequestRepository;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.ComparisonAttributeRepository;
import com.affiliate.service.repository.ComparisonAttributeValueRepository;
import com.affiliate.service.repository.ComparisonProductRepository;
import com.affiliate.service.repository.ComparisonRepository;
import com.affiliate.service.repository.ComparisonSpecification;
import com.affiliate.service.repository.ProductAttributeRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.repository.ProductSpecificationRepository;
import com.affiliate.service.repository.TagRepository;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.service.AiService;
import com.affiliate.service.service.ComparisonService;
import com.affiliate.service.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ComparisonServiceImpl implements ComparisonService {

    private static final int AI_PROMPT_CONTENT_LIMIT = 2000;

    private final ComparisonRepository comparisonRepository;
    private final ComparisonProductRepository comparisonProductRepository;
    private final ComparisonAttributeRepository comparisonAttributeRepository;
    private final ComparisonAttributeValueRepository comparisonAttributeValueRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductSpecificationRepository productSpecificationRepository;
    private final ProductAttributeRepository productAttributeRepository;
    private final AiGenerationRequestRepository aiGenerationRequestRepository;
    private final AiService aiService;
    private final ComparisonMapper comparisonMapper;

    @Override
    public ComparisonResponse create(ComparisonRequest request, UUID authorUserId) {
        Category category = resolveCategory(request.categoryId());
        Set<Tag> tags = resolveTags(request.tagIds());
        User author = authorUserId != null ? findUserOrThrow(authorUserId) : null;
        String slug = resolveSlugForCreate(request.title(), request.slug());

        Comparison comparison = Comparison.builder()
                .title(request.title().trim())
                .slug(slug)
                .excerpt(request.excerpt())
                .content(request.content())
                .featuredImageUrl(request.featuredImageUrl())
                .category(category)
                .author(author)
                .tags(tags)
                .status(ComparisonStatus.DRAFT)
                .featured(request.featured() != null ? request.featured() : false)
                .aiGenerated(false)
                .build();

        return toResponse(comparisonRepository.save(comparison));
    }

    @Override
    public ComparisonResponse update(UUID id, ComparisonRequest request) {
        Comparison comparison = findComparisonOrThrow(id);
        applyContentFields(comparison, request);
        return toResponse(comparisonRepository.save(comparison));
    }

    @Override
    public void delete(UUID id) {
        comparisonRepository.delete(findComparisonOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ComparisonResponse getById(UUID id) {
        return toResponse(findComparisonOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ComparisonResponse getBySlug(String slug) {
        Comparison comparison = comparisonRepository.findBySlug(slug)
                .orElseThrow(() -> new ComparisonNotFoundException(slug));
        return toResponse(comparison);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComparisonResponse> search(ComparisonSearchRequest criteria, Pageable pageable) {
        Specification<Comparison> spec = ComparisonSpecification.fromCriteria(criteria);
        return comparisonRepository.findAll(spec, pageable).map(this::toResponse);
    }

    // Explicitly forces status back to DRAFT (e.g. pulling an in-review or
    // scheduled comparison back for further edits), distinct from update()
    // which never touches workflow state.
    @Override
    public ComparisonResponse saveDraft(UUID id, ComparisonRequest request) {
        Comparison comparison = findComparisonOrThrow(id);
        applyContentFields(comparison, request);
        comparison.setStatus(ComparisonStatus.DRAFT);
        comparison.setScheduledPublishAt(null);
        return toResponse(comparisonRepository.save(comparison));
    }

    @Override
    public ComparisonResponse submitForReview(UUID id) {
        Comparison comparison = findComparisonOrThrow(id);

        if (comparison.getStatus() != ComparisonStatus.DRAFT) {
            throw new InvalidComparisonStatusTransitionException(id, comparison.getStatus(), ComparisonStatus.IN_REVIEW);
        }

        comparison.setStatus(ComparisonStatus.IN_REVIEW);
        return toResponse(comparisonRepository.save(comparison));
    }

    @Override
    public ComparisonResponse publish(UUID id) {
        Comparison comparison = findComparisonOrThrow(id);

        if (comparison.getStatus() == ComparisonStatus.PUBLISHED) {
            throw new InvalidComparisonStatusTransitionException(id, comparison.getStatus(), ComparisonStatus.PUBLISHED);
        }

        comparison.setStatus(ComparisonStatus.PUBLISHED);
        comparison.setPublishedAt(Instant.now());
        comparison.setScheduledPublishAt(null);

        return toResponse(comparisonRepository.save(comparison));
    }

    @Override
    public ComparisonResponse schedulePublication(UUID id, ComparisonSchedulePublicationRequest request) {
        Comparison comparison = findComparisonOrThrow(id);

        if (comparison.getStatus() == ComparisonStatus.PUBLISHED) {
            throw new InvalidComparisonStatusTransitionException(id, comparison.getStatus(), ComparisonStatus.SCHEDULED);
        }

        comparison.setStatus(ComparisonStatus.SCHEDULED);
        comparison.setScheduledPublishAt(request.scheduledPublishAt());

        return toResponse(comparisonRepository.save(comparison));
    }

    // Runs every minute; flips any SCHEDULED comparison whose target time has
    // arrived over to PUBLISHED - mirrors Blog/BuyingGuide's scheduler.
    @Scheduled(fixedDelay = 60000)
    @Override
    public void publishDueScheduledComparisons() {
        List<Comparison> dueComparisons = comparisonRepository
                .findByStatusAndScheduledPublishAtLessThanEqual(ComparisonStatus.SCHEDULED, Instant.now());

        for (Comparison comparison : dueComparisons) {
            comparison.setStatus(ComparisonStatus.PUBLISHED);
            comparison.setPublishedAt(Instant.now());
            comparison.setScheduledPublishAt(null);
        }
        comparisonRepository.saveAll(dueComparisons);
    }

    @Override
    public ComparisonResponse addProduct(UUID comparisonId, ComparisonProductRequest request) {
        Comparison comparison = findComparisonOrThrow(comparisonId);
        Product product = findProductOrThrow(request.productId());

        if (comparisonProductRepository.existsByComparisonIdAndProductId(comparisonId, request.productId())) {
            throw new DuplicateComparisonProductException(comparisonId, request.productId());
        }

        ComparisonProduct item = ComparisonProduct.builder()
                .comparison(comparison)
                .product(product)
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .highlightLabel(request.highlightLabel())
                .note(request.note())
                .badge(request.badge())
                .overallScore(request.overallScore())
                .performanceScore(request.performanceScore())
                .comfortScore(request.comfortScore())
                .durabilityScore(request.durabilityScore())
                .designScore(request.designScore())
                .valueScore(request.valueScore())
                .build();
        comparisonProductRepository.save(item);

        return toResponse(comparison);
    }

    @Override
    public ComparisonResponse updateProduct(UUID comparisonId, UUID itemId, ComparisonProductRequest request) {
        Comparison comparison = findComparisonOrThrow(comparisonId);
        ComparisonProduct item = findComparisonProductOrThrow(comparisonId, itemId);

        if (!item.getProduct().getId().equals(request.productId())) {
            if (comparisonProductRepository.existsByComparisonIdAndProductId(comparisonId, request.productId())) {
                throw new DuplicateComparisonProductException(comparisonId, request.productId());
            }
            item.setProduct(findProductOrThrow(request.productId()));
        }

        if (request.displayOrder() != null) {
            item.setDisplayOrder(request.displayOrder());
        }
        item.setHighlightLabel(request.highlightLabel());
        item.setNote(request.note());
        item.setBadge(request.badge());
        item.setOverallScore(request.overallScore());
        item.setPerformanceScore(request.performanceScore());
        item.setComfortScore(request.comfortScore());
        item.setDurabilityScore(request.durabilityScore());
        item.setDesignScore(request.designScore());
        item.setValueScore(request.valueScore());
        comparisonProductRepository.save(item);

        return toResponse(comparison);
    }

    @Override
    public ComparisonResponse removeProduct(UUID comparisonId, UUID itemId) {
        Comparison comparison = findComparisonOrThrow(comparisonId);
        ComparisonProduct item = findComparisonProductOrThrow(comparisonId, itemId);

        comparisonProductRepository.delete(item);
        return toResponse(comparison);
    }

    // Automatic comparison table + product attribute comparison: rebuilds the
    // attribute rows from scratch out of each compared product's specs and
    // attributes (specs take precedence over an attribute of the same name),
    // so the table always reflects the products' current data rather than
    // drifting out of sync. A name that isn't present for a given product
    // simply has no value in that column.
    @Override
    public ComparisonResponse generateComparisonTable(UUID comparisonId) {
        Comparison comparison = findComparisonOrThrow(comparisonId);
        List<ComparisonProduct> comparisonProducts =
                comparisonProductRepository.findByComparisonIdOrderByDisplayOrderAsc(comparisonId);

        comparisonAttributeRepository.deleteByComparisonId(comparisonId);

        Map<UUID, Map<String, String>> valuesByComparisonProductId = new LinkedHashMap<>();
        Set<String> attributeNames = new LinkedHashSet<>();

        for (ComparisonProduct comparisonProduct : comparisonProducts) {
            UUID productId = comparisonProduct.getProduct().getId();
            Map<String, String> valuesByName = new LinkedHashMap<>();

            for (ProductSpecification spec : productSpecificationRepository.findByProductIdOrderByDisplayOrderAsc(productId)) {
                valuesByName.put(spec.getName(), spec.getValue());
            }
            for (ProductAttribute attribute : productAttributeRepository.findByProductIdOrderByDisplayOrderAsc(productId)) {
                valuesByName.putIfAbsent(attribute.getName(), attribute.getValue());
            }

            valuesByComparisonProductId.put(comparisonProduct.getId(), valuesByName);
            attributeNames.addAll(valuesByName.keySet());
        }

        int order = 0;
        for (String name : attributeNames) {
            ComparisonAttribute attribute = comparisonAttributeRepository.save(
                    ComparisonAttribute.builder()
                            .comparison(comparison)
                            .name(name)
                            .displayOrder(order++)
                            .build());

            for (ComparisonProduct comparisonProduct : comparisonProducts) {
                String value = valuesByComparisonProductId.get(comparisonProduct.getId()).get(name);
                if (value != null) {
                    comparisonAttributeValueRepository.save(
                            ComparisonAttributeValue.builder()
                                    .comparisonAttribute(attribute)
                                    .comparisonProduct(comparisonProduct)
                                    .value(value)
                                    .build());
                }
            }
        }

        return toResponse(comparison);
    }

    // Closes the AI integration loop: turns a completed COMPARISON generation
    // into a real, editable draft comparison, and links the generation
    // record back to the comparison it produced.
    @Override
    public ComparisonResponse createFromAiGeneration(ComparisonFromAiRequest request, UUID authorUserId) {
        AiGenerationRequest generation = aiGenerationRequestRepository.findById(request.generationRequestId())
                .orElseThrow(() -> new AiGenerationRequestNotFoundException(request.generationRequestId()));

        if (generation.getContentType() != AiContentType.COMPARISON) {
            throw new InvalidAiGenerationContentTypeException(
                    generation.getId(), generation.getContentType(), AiContentType.COMPARISON);
        }
        if (generation.getStatus() != AiGenerationStatus.COMPLETED) {
            throw new AiGenerationNotCompletedException(generation.getId(), generation.getStatus());
        }

        Category category = resolveCategory(request.categoryId());
        Set<Tag> tags = resolveTags(request.tagIds());
        User author = authorUserId != null ? findUserOrThrow(authorUserId) : null;
        String slug = resolveSlugForCreate(request.title(), request.slug());

        Comparison comparison = Comparison.builder()
                .title(request.title().trim())
                .slug(slug)
                .excerpt(request.excerpt())
                .content(generation.getGeneratedContent())
                .category(category)
                .author(author)
                .tags(tags)
                .status(ComparisonStatus.DRAFT)
                .featured(request.featured() != null ? request.featured() : false)
                .aiGenerated(true)
                .build();

        Comparison saved = comparisonRepository.save(comparison);

        generation.setReferenceId(saved.getId());
        aiGenerationRequestRepository.save(generation);

        return toResponse(saved);
    }

    @Override
    public AiGenerationRequestResponse generateProsAndCons(UUID comparisonId, ComparisonProsConsGenerationRequest request,
                                                            UUID requestedByUserId) {
        Comparison comparison = findComparisonOrThrow(comparisonId);
        List<ComparisonProduct> products = comparisonProductRepository.findByComparisonIdOrderByDisplayOrderAsc(comparisonId);
        String prompt = buildProsConsPrompt(comparison, products);
        UUID aiProviderId = request != null ? request.aiProviderId() : null;

        AiGenerateContentRequest generateRequest =
                new AiGenerateContentRequest(AiContentType.PROS_CONS, comparisonId, prompt, aiProviderId);
        return aiService.generateContent(generateRequest, requestedByUserId);
    }

    @Override
    public AiGenerationRequestResponse generateFaq(UUID comparisonId, ComparisonFaqGenerationRequest request,
                                                    UUID requestedByUserId) {
        Comparison comparison = findComparisonOrThrow(comparisonId);
        String prompt = buildFaqPrompt(comparison);
        UUID aiProviderId = request != null ? request.aiProviderId() : null;

        AiGenerateContentRequest generateRequest =
                new AiGenerateContentRequest(AiContentType.FAQ, comparisonId, prompt, aiProviderId);
        return aiService.generateContent(generateRequest, requestedByUserId);
    }

    // Deterministic "engine": the winner itself is selected by rating (see
    // determineWinner), then a plain-language justification is composed from
    // the actual rating/price numbers - not AI-generated, so the reasoning
    // always matches the underlying data exactly.
    @Override
    @Transactional(readOnly = true)
    public ComparisonWinnerResponse getWinnerRecommendation(UUID comparisonId) {
        findComparisonOrThrow(comparisonId);
        List<ComparisonProduct> products = comparisonProductRepository.findByComparisonIdOrderByDisplayOrderAsc(comparisonId);
        ComparisonProduct winner = determineWinner(products);

        if (winner == null) {
            return new ComparisonWinnerResponse(null, null, null, null, null,
                    "No compared products have a rating yet, so a winner cannot be determined.");
        }

        Product winningProduct = winner.getProduct();
        return new ComparisonWinnerResponse(
                winner.getId(),
                winningProduct.getId(),
                winningProduct.getName(),
                winningProduct.getRating(),
                effectivePrice(winner),
                buildWinnerReason(products, winner)
        );
    }

    // Deterministic, not AI: valid JSON-LD needs to be reliably correct, and
    // every field here is already a direct property of the comparison/products.
    @Override
    @Transactional(readOnly = true)
    public SchemaOrgComparisonResponse generateProductComparisonSchema(UUID comparisonId) {
        Comparison comparison = findComparisonOrThrow(comparisonId);
        List<ComparisonProduct> products = comparisonProductRepository.findByComparisonIdOrderByDisplayOrderAsc(comparisonId);

        String description = comparison.getExcerpt() != null && !comparison.getExcerpt().isBlank()
                ? comparison.getExcerpt()
                : truncate(comparison.getContent(), 300);

        List<SchemaOrgComparisonListItem> items = new ArrayList<>();
        int position = 1;
        for (ComparisonProduct comparisonProduct : products) {
            Product product = comparisonProduct.getProduct();
            BigDecimal price = product.getDiscountPrice() != null ? product.getDiscountPrice() : product.getPrice();
            // Product has no currency field yet - USD is a placeholder until multi-currency support exists.
            SchemaOrgOffer offer = price != null ? new SchemaOrgOffer("Offer", price.toString(), "USD", null) : null;

            SchemaOrgComparisonProduct productItem = new SchemaOrgComparisonProduct(
                    "Product", product.getName(), product.getImageUrl(), product.getAffiliateUrl(), offer);
            items.add(new SchemaOrgComparisonListItem("ListItem", position++, productItem));
        }

        return new SchemaOrgComparisonResponse("https://schema.org", "ItemList", comparison.getTitle(), description, items.size(), items);
    }

    // Algorithmic relatedness (no manually-curated link table): same category
    // scores 2, each shared tag scores 1, PUBLISHED-only, ranked descending
    // with recency as a tiebreaker - mirrors BuyingGuideServiceImpl.
    @Override
    @Transactional(readOnly = true)
    public List<ComparisonResponse> getRelatedComparisons(UUID comparisonId, int limit) {
        Comparison source = findComparisonOrThrow(comparisonId);
        Set<UUID> sourceTagIds = source.getTags().stream().map(Tag::getId).collect(Collectors.toSet());

        Map<UUID, Comparison> candidates = new LinkedHashMap<>();
        if (source.getCategory() != null) {
            comparisonRepository
                    .findByStatusAndCategoryIdAndIdNot(ComparisonStatus.PUBLISHED, source.getCategory().getId(), comparisonId)
                    .forEach(c -> candidates.put(c.getId(), c));
        }
        for (UUID tagId : sourceTagIds) {
            comparisonRepository.findByStatusAndTagsIdAndIdNot(ComparisonStatus.PUBLISHED, tagId, comparisonId)
                    .forEach(c -> candidates.put(c.getId(), c));
        }

        Comparator<Comparison> byScoreThenRecency = Comparator
                .comparingInt((Comparison c) -> relatedScore(source, sourceTagIds, c))
                .reversed()
                .thenComparing(Comparison::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder()));

        return candidates.values().stream()
                .sorted(byScoreThenRecency)
                .limit(limit)
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComparisonResponse> getPopularComparisons(Pageable pageable) {
        return comparisonRepository.findByStatusOrderByViewCountDesc(ComparisonStatus.PUBLISHED, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComparisonResponse> getFeaturedComparisons(Pageable pageable) {
        return comparisonRepository.findByStatusAndFeaturedTrueOrderByPublishedAtDesc(ComparisonStatus.PUBLISHED, pageable)
                .map(this::toResponse);
    }

    // Deliberately not a side effect of getById/getBySlug (those stay pure
    // reads) - the caller records a view explicitly once content is actually consumed.
    @Override
    public void recordView(UUID comparisonId) {
        Comparison comparison = findComparisonOrThrow(comparisonId);
        comparison.setViewCount(comparison.getViewCount() + 1);
        comparisonRepository.save(comparison);
    }

    private int relatedScore(Comparison source, Set<UUID> sourceTagIds, Comparison candidate) {
        int score = 0;
        if (source.getCategory() != null && candidate.getCategory() != null
                && source.getCategory().getId().equals(candidate.getCategory().getId())) {
            score += 2;
        }
        score += (int) candidate.getTags().stream().filter(t -> sourceTagIds.contains(t.getId())).count();
        return score;
    }

    // Algorithmic, not manually curated: the compared product with the
    // highest rating wins; ties are broken by the lowest effective price
    // (discount price when set), then by display order for determinism.
    // Products without a rating are not eligible to win. Returns null when
    // no compared product has a rating.
    private ComparisonProduct determineWinner(List<ComparisonProduct> products) {
        Comparator<ComparisonProduct> byRatingThenPriceThenOrder = Comparator
                .comparing((ComparisonProduct item) -> item.getProduct().getRating(), Comparator.nullsLast(Comparator.naturalOrder()))
                .reversed()
                .thenComparing(this::effectivePrice, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparingInt(ComparisonProduct::getDisplayOrder);

        return products.stream()
                .filter(item -> item.getProduct().getRating() != null)
                .min(byRatingThenPriceThenOrder)
                .orElse(null);
    }

    private String buildWinnerReason(List<ComparisonProduct> products, ComparisonProduct winner) {
        Product winningProduct = winner.getProduct();

        ComparisonProduct runnerUp = products.stream()
                .filter(item -> !item.getId().equals(winner.getId()))
                .filter(item -> item.getProduct().getRating() != null)
                .max(Comparator.comparing(item -> item.getProduct().getRating()))
                .orElse(null);

        StringBuilder reason = new StringBuilder()
                .append(winningProduct.getName())
                .append(" wins with a rating of ")
                .append(winningProduct.getRating())
                .append("/5");

        if (runnerUp != null) {
            reason.append(", ahead of ").append(runnerUp.getProduct().getName())
                    .append(" (").append(runnerUp.getProduct().getRating()).append("/5)");
        }

        BigDecimal winnerPrice = effectivePrice(winner);
        if (winnerPrice != null) {
            reason.append(". Priced at $").append(winnerPrice);

            if (runnerUp != null) {
                BigDecimal runnerUpPrice = effectivePrice(runnerUp);
                if (runnerUpPrice != null) {
                    int priceComparison = winnerPrice.compareTo(runnerUpPrice);
                    if (priceComparison < 0) {
                        reason.append(", which is also cheaper than ").append(runnerUp.getProduct().getName());
                    } else if (priceComparison > 0) {
                        reason.append(", though it costs more than ").append(runnerUp.getProduct().getName());
                    }
                }
            }
        }
        reason.append(".");
        return reason.toString();
    }

    private BigDecimal effectivePrice(ComparisonProduct item) {
        Product product = item.getProduct();
        return product.getDiscountPrice() != null ? product.getDiscountPrice() : product.getPrice();
    }

    private String buildProsConsPrompt(Comparison comparison, List<ComparisonProduct> products) {
        String productNames = products.stream()
                .map(item -> item.getProduct().getName())
                .collect(Collectors.joining(", "));
        String truncatedContent = truncate(comparison.getContent(), AI_PROMPT_CONTENT_LIMIT);

        return """
                Generate a pros and cons list for each of the following products, based on the comparison below. \
                List 3-5 pros and 3-5 cons per product.

                Title: %s
                Products: %s
                Comparison content: %s
                """.formatted(
                comparison.getTitle(),
                productNames.isBlank() ? "(none added yet)" : productNames,
                truncatedContent != null ? truncatedContent : "");
    }

    private String buildFaqPrompt(Comparison comparison) {
        String truncatedContent = truncate(comparison.getContent(), AI_PROMPT_CONTENT_LIMIT);

        return """
                Generate a list of 5-8 frequently asked questions, with concise answers, that readers of the \
                following product comparison would likely have.

                Title: %s
                Excerpt: %s
                Content: %s
                """.formatted(
                comparison.getTitle(),
                comparison.getExcerpt() != null ? comparison.getExcerpt() : "",
                truncatedContent != null ? truncatedContent : "");
    }

    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    private ComparisonResponse toResponse(Comparison comparison) {
        List<ComparisonProduct> products =
                comparisonProductRepository.findByComparisonIdOrderByDisplayOrderAsc(comparison.getId());
        List<ComparisonAttribute> attributes =
                comparisonAttributeRepository.findByComparisonIdOrderByDisplayOrderAsc(comparison.getId());
        List<ComparisonAttributeValue> attributeValues =
                comparisonAttributeValueRepository.findByComparisonAttribute_Comparison_Id(comparison.getId());
        ComparisonProduct winner = determineWinner(products);

        return comparisonMapper.toResponse(comparison, products, attributes, attributeValues, winner);
    }

    private void applyContentFields(Comparison comparison, ComparisonRequest request) {
        comparison.setCategory(resolveCategory(request.categoryId()));
        comparison.setTags(resolveTags(request.tagIds()));
        comparison.setSlug(resolveSlugForUpdate(comparison, request));
        comparison.setTitle(request.title().trim());
        comparison.setExcerpt(request.excerpt());
        comparison.setContent(request.content());
        comparison.setFeaturedImageUrl(request.featuredImageUrl());
        if (request.featured() != null) {
            comparison.setFeatured(request.featured());
        }
    }

    private Comparison findComparisonOrThrow(UUID id) {
        return comparisonRepository.findById(id)
                .orElseThrow(() -> new ComparisonNotFoundException(id));
    }

    private ComparisonProduct findComparisonProductOrThrow(UUID comparisonId, UUID itemId) {
        ComparisonProduct item = comparisonProductRepository.findById(itemId)
                .orElseThrow(() -> new ComparisonProductNotFoundException(itemId));
        if (!item.getComparison().getId().equals(comparisonId)) {
            throw new ComparisonProductNotFoundException(itemId);
        }
        return item;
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

        if (comparisonRepository.existsBySlug(base)) {
            throw new ComparisonAlreadyExistsException(base);
        }
        return base;
    }

    private String resolveSlugForUpdate(Comparison comparison, ComparisonRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.title() : request.slug());

        if (base.equals(comparison.getSlug())) {
            return base;
        }

        if (autoGenerate) {
            return generateUniqueSlug(base, comparison.getId());
        }

        if (comparisonRepository.existsBySlug(base)) {
            throw new ComparisonAlreadyExistsException(base);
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
        return comparisonRepository.findBySlug(slug)
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .isPresent();
    }
}
