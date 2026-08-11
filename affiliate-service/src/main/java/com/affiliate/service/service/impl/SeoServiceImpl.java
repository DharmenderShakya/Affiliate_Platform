package com.affiliate.service.service.impl;

import com.affiliate.service.config.SeoProperties;
import com.affiliate.service.dto.request.AiGenerateContentRequest;
import com.affiliate.service.dto.request.SeoMetadataRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.BreadcrumbItem;
import com.affiliate.service.dto.response.DuplicateContentGroup;
import com.affiliate.service.dto.response.DuplicateContentItem;
import com.affiliate.service.dto.response.OpenGraphTagsResponse;
import com.affiliate.service.dto.response.SchemaOrgArticleResponse;
import com.affiliate.service.dto.response.SchemaOrgAuthor;
import com.affiliate.service.dto.response.SchemaOrgBrand;
import com.affiliate.service.dto.response.SchemaOrgOffer;
import com.affiliate.service.dto.response.SchemaOrgProductResponse;
import com.affiliate.service.dto.response.SchemaOrgWebPageResponse;
import com.affiliate.service.dto.response.SeoAiOptimizationResponse;
import com.affiliate.service.dto.response.SeoCheckItem;
import com.affiliate.service.dto.response.SeoMetadataResponse;
import com.affiliate.service.dto.response.SeoScoreResponse;
import com.affiliate.service.dto.response.SeoValidationResponse;
import com.affiliate.service.dto.response.TwitterCardTagsResponse;
import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationStatus;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.BlogArticle;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.RobotsDirectiveType;
import com.affiliate.service.entity.RobotsRule;
import com.affiliate.service.entity.SeoEntityType;
import com.affiliate.service.entity.SeoMetadata;
import com.affiliate.service.entity.SitemapEntry;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.InvalidSeoMetadataException;
import com.affiliate.service.exception.SeoEntityReferenceNotFoundException;
import com.affiliate.service.exception.SeoMetadataAlreadyExistsException;
import com.affiliate.service.exception.SeoMetadataNotFoundException;
import com.affiliate.service.mapper.SeoMetadataMapper;
import com.affiliate.service.repository.BlogArticleRepository;
import com.affiliate.service.repository.BrandRepository;
import com.affiliate.service.repository.BuyingGuideRepository;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.ComparisonRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.repository.RobotsRuleRepository;
import com.affiliate.service.repository.SeoMetadataRepository;
import com.affiliate.service.repository.SitemapEntryRepository;
import com.affiliate.service.service.AiService;
import com.affiliate.service.service.SeoService;
import com.affiliate.service.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SeoServiceImpl implements SeoService {

    private static final int SEO_PROMPT_CONTENT_LIMIT = 2000;
    private static final int MAX_SITEMAP_ENTRIES = 50_000;
    private static final DateTimeFormatter SITEMAP_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);
    private static final Pattern AI_TITLE_PATTERN = Pattern.compile("(?im)^\\s*Title:\\s*(.+)$");
    private static final Pattern AI_DESCRIPTION_PATTERN = Pattern.compile("(?im)^\\s*Description:\\s*(.+)$");

    private final SeoMetadataRepository seoMetadataRepository;
    private final SitemapEntryRepository sitemapEntryRepository;
    private final RobotsRuleRepository robotsRuleRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final BlogArticleRepository blogArticleRepository;
    private final BuyingGuideRepository buyingGuideRepository;
    private final ComparisonRepository comparisonRepository;
    private final AiService aiService;
    private final SeoMetadataMapper seoMetadataMapper;
    private final SeoProperties seoProperties;

    @Override
    public SeoMetadataResponse createMetadata(SeoMetadataRequest request) {
        SeoValidationResponse validation = validateMetadata(request);
        if (!validation.valid()) {
            throw new InvalidSeoMetadataException(validation.errors());
        }

        SeoEntityType entityType = request.entityType();
        UUID entityId = request.entityId();

        if (entityType != SeoEntityType.CUSTOM_PAGE) {
            resolveEntity(entityType, entityId);
            if (seoMetadataRepository.existsByEntityTypeAndEntityId(entityType, entityId)) {
                throw new SeoMetadataAlreadyExistsException(entityType, entityId);
            }
        }

        String urlPath = resolveUrlPathForCreate(request);
        if (seoMetadataRepository.existsByUrlPath(urlPath)) {
            throw new SeoMetadataAlreadyExistsException(urlPath);
        }

        String canonicalUrl = request.canonicalUrl() != null && !request.canonicalUrl().isBlank()
                ? request.canonicalUrl()
                : generateCanonicalUrl(urlPath);

        SeoMetadata metadata = SeoMetadata.builder()
                .entityType(entityType)
                .entityId(entityType == SeoEntityType.CUSTOM_PAGE ? null : entityId)
                .urlPath(urlPath)
                .metaTitle(request.metaTitle())
                .metaDescription(request.metaDescription())
                .metaKeywords(request.metaKeywords())
                .canonicalUrl(canonicalUrl)
                .robotsIndex(request.robotsIndex() == null || request.robotsIndex())
                .robotsFollow(request.robotsFollow() == null || request.robotsFollow())
                .ogTitle(request.ogTitle())
                .ogDescription(request.ogDescription())
                .ogImageUrl(request.ogImageUrl())
                .twitterTitle(request.twitterTitle())
                .twitterDescription(request.twitterDescription())
                .twitterImageUrl(request.twitterImageUrl())
                .build();

        return seoMetadataMapper.toResponse(seoMetadataRepository.save(metadata));
    }

    @Override
    public SeoMetadataResponse updateMetadata(UUID id, SeoMetadataRequest request) {
        SeoMetadata metadata = findMetadataOrThrow(id);

        SeoValidationResponse validation = validateMetadata(request);
        if (!validation.valid()) {
            throw new InvalidSeoMetadataException(validation.errors());
        }

        SeoEntityType entityType = request.entityType();
        UUID entityId = request.entityId();

        if (entityType != SeoEntityType.CUSTOM_PAGE) {
            resolveEntity(entityType, entityId);
            if (isDuplicate(entityType, entityId, null, id)) {
                throw new SeoMetadataAlreadyExistsException(entityType, entityId);
            }
        }

        String urlPath = request.urlPath() != null && !request.urlPath().isBlank()
                ? normalizeUrlPath(request.urlPath())
                : metadata.getUrlPath();

        if (!urlPath.equals(metadata.getUrlPath()) && isDuplicate(null, null, urlPath, id)) {
            throw new SeoMetadataAlreadyExistsException(urlPath);
        }

        String canonicalUrl = request.canonicalUrl() != null && !request.canonicalUrl().isBlank()
                ? request.canonicalUrl()
                : generateCanonicalUrl(urlPath);

        metadata.setEntityType(entityType);
        metadata.setEntityId(entityType == SeoEntityType.CUSTOM_PAGE ? null : entityId);
        metadata.setUrlPath(urlPath);
        metadata.setMetaTitle(request.metaTitle());
        metadata.setMetaDescription(request.metaDescription());
        metadata.setMetaKeywords(request.metaKeywords());
        metadata.setCanonicalUrl(canonicalUrl);
        metadata.setRobotsIndex(request.robotsIndex() == null || request.robotsIndex());
        metadata.setRobotsFollow(request.robotsFollow() == null || request.robotsFollow());
        metadata.setOgTitle(request.ogTitle());
        metadata.setOgDescription(request.ogDescription());
        metadata.setOgImageUrl(request.ogImageUrl());
        metadata.setTwitterTitle(request.twitterTitle());
        metadata.setTwitterDescription(request.twitterDescription());
        metadata.setTwitterImageUrl(request.twitterImageUrl());

        return seoMetadataMapper.toResponse(seoMetadataRepository.save(metadata));
    }

    @Override
    @Transactional(readOnly = true)
    public SeoMetadataResponse getMetadata(UUID id) {
        return seoMetadataMapper.toResponse(findMetadataOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public SeoMetadataResponse getMetadataByEntity(SeoEntityType entityType, UUID entityId) {
        SeoMetadata metadata = seoMetadataRepository.findByEntityTypeAndEntityId(entityType, entityId)
                .orElseThrow(() -> new SeoMetadataNotFoundException(entityType, entityId));
        return seoMetadataMapper.toResponse(metadata);
    }

    // Delegates entirely to the existing AI infrastructure (Strategy Pattern,
    // tracking, retry) - only the prompt construction is SEO-specific, mirroring
    // BlogService/BuyingGuideService's own generateSeoMetadata methods but
    // generalized across every SEO-capable entity type.
    @Override
    public AiGenerationRequestResponse generateAiSeo(SeoEntityType entityType, UUID entityId, UUID aiProviderId,
                                                       UUID requestedByUserId) {
        if (entityType == SeoEntityType.CUSTOM_PAGE) {
            throw new InvalidSeoMetadataException(
                    List.of("AI SEO generation requires a source entity and is not supported for CUSTOM_PAGE"));
        }

        ResolvedEntity entity = resolveEntity(entityType, entityId);
        String prompt = buildAiSeoPrompt(entityType, entity);

        AiGenerateContentRequest generateRequest =
                new AiGenerateContentRequest(AiContentType.SEO_META, entityId, prompt, aiProviderId);
        return aiService.generateContent(generateRequest, requestedByUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public String generateSitemap() {
        String baseUrl = normalizedBaseUrl();
        List<SitemapEntry> entries = sitemapEntryRepository.findByActiveTrueOrderByUrlPathAsc();

        if (entries.size() > MAX_SITEMAP_ENTRIES) {
            log.warn("Sitemap has {} active entries, exceeding the {}-URL cap for a single sitemap file (the "
                            + "sitemaps.org limit); truncating to the first {}. Split entries across multiple "
                            + "sitemap files behind a sitemap index once this is regularly exceeded.",
                    entries.size(), MAX_SITEMAP_ENTRIES, MAX_SITEMAP_ENTRIES);
            entries = entries.subList(0, MAX_SITEMAP_ENTRIES);
        }

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (SitemapEntry entry : entries) {
            xml.append("  <url>\n");
            xml.append("    <loc>").append(escapeXml(baseUrl + entry.getUrlPath())).append("</loc>\n");
            xml.append("    <lastmod>").append(SITEMAP_DATE_FORMAT.format(entry.getUpdatedAt())).append("</lastmod>\n");
            xml.append("    <changefreq>").append(entry.getChangeFrequency().name().toLowerCase()).append("</changefreq>\n");
            xml.append("    <priority>").append(entry.getPriority()).append("</priority>\n");
            xml.append("  </url>\n");
        }
        xml.append("</urlset>\n");
        return xml.toString();
    }

    @Override
    @Transactional(readOnly = true)
    public String generateRobotsTxt() {
        List<RobotsRule> rules = robotsRuleRepository.findAllByOrderByDisplayOrderAsc();

        Map<String, List<RobotsRule>> byUserAgent = new LinkedHashMap<>();
        for (RobotsRule rule : rules) {
            byUserAgent.computeIfAbsent(rule.getUserAgent(), k -> new ArrayList<>()).add(rule);
        }

        StringBuilder txt = new StringBuilder();
        if (byUserAgent.isEmpty()) {
            txt.append("User-agent: *\n");
            txt.append("Allow: /\n");
        } else {
            for (Map.Entry<String, List<RobotsRule>> group : byUserAgent.entrySet()) {
                txt.append("User-agent: ").append(group.getKey()).append("\n");
                for (RobotsRule rule : group.getValue()) {
                    String directive = rule.getDirectiveType() == RobotsDirectiveType.ALLOW ? "Allow" : "Disallow";
                    txt.append(directive).append(": ").append(rule.getPath()).append("\n");
                }
                txt.append("\n");
            }
        }
        txt.append("Sitemap: ").append(normalizedBaseUrl()).append("/sitemap.xml\n");
        return txt.toString();
    }

    @Override
    @Transactional(readOnly = true)
    public SeoScoreResponse calculateSeoScore(UUID metadataId) {
        SeoMetadata metadata = findMetadataOrThrow(metadataId);

        List<SeoCheckItem> checks = new ArrayList<>();
        checks.add(lengthCheck("Meta title", metadata.getMetaTitle(), 30, 60, 20));
        checks.add(lengthCheck("Meta description", metadata.getMetaDescription(), 70, 160, 20));
        checks.add(new SeoCheckItem("Canonical URL present", isPresent(metadata.getCanonicalUrl()), 10,
                isPresent(metadata.getCanonicalUrl()) ? "Canonical URL is set" : "Canonical URL is missing"));
        checks.add(new SeoCheckItem("URL path length", isPresent(metadata.getUrlPath()) && metadata.getUrlPath().length() <= 75, 10,
                isPresent(metadata.getUrlPath()) && metadata.getUrlPath().length() <= 75
                        ? "URL path length is reasonable"
                        : "URL path is missing or too long (over 75 characters)"));
        checks.add(new SeoCheckItem("Indexable", metadata.isRobotsIndex(), 10,
                metadata.isRobotsIndex() ? "Page is indexable by search engines" : "Page is set to noindex"));
        checks.add(new SeoCheckItem("Open Graph title/description",
                isPresent(metadata.getOgTitle()) && isPresent(metadata.getOgDescription()), 10,
                isPresent(metadata.getOgTitle()) && isPresent(metadata.getOgDescription())
                        ? "Open Graph title and description are set"
                        : "Open Graph title and/or description are missing"));
        checks.add(new SeoCheckItem("Open Graph image", isPresent(metadata.getOgImageUrl()), 10,
                isPresent(metadata.getOgImageUrl()) ? "Open Graph image is set" : "Open Graph image is missing"));
        checks.add(new SeoCheckItem("Meta keywords", isPresent(metadata.getMetaKeywords()), 5,
                isPresent(metadata.getMetaKeywords()) ? "Meta keywords are set" : "Meta keywords are missing"));
        checks.add(new SeoCheckItem("Twitter title/description",
                isPresent(metadata.getTwitterTitle()) && isPresent(metadata.getTwitterDescription()), 5,
                isPresent(metadata.getTwitterTitle()) && isPresent(metadata.getTwitterDescription())
                        ? "Twitter title and description are set"
                        : "Twitter title and/or description are missing"));

        int score = checks.stream().mapToInt(c -> c.passed() ? c.weight() : 0).sum();
        return new SeoScoreResponse(metadataId, score, gradeFor(score), checks);
    }

    @Override
    @Transactional(readOnly = true)
    public SeoValidationResponse validateMetadata(SeoMetadataRequest request) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        if (request.entityType() == null) {
            errors.add("entityType is required");
        } else if (request.entityType() == SeoEntityType.CUSTOM_PAGE) {
            if (request.urlPath() == null || request.urlPath().isBlank()) {
                errors.add("urlPath is required for CUSTOM_PAGE entries");
            }
        } else if (request.entityId() == null) {
            errors.add("entityId is required for entity type " + request.entityType());
        }

        if (request.urlPath() != null && !request.urlPath().isBlank() && !request.urlPath().startsWith("/")) {
            errors.add("urlPath must start with '/'");
        }

        if (request.metaTitle() == null || request.metaTitle().isBlank()) {
            warnings.add("metaTitle is missing; search engines will fall back to the page title");
        } else if (request.metaTitle().length() < 30 || request.metaTitle().length() > 60) {
            warnings.add("metaTitle should be between 30 and 60 characters for optimal display");
        }

        if (request.metaDescription() == null || request.metaDescription().isBlank()) {
            warnings.add("metaDescription is missing; search engines will auto-generate a snippet");
        } else if (request.metaDescription().length() < 70 || request.metaDescription().length() > 160) {
            warnings.add("metaDescription should be between 70 and 160 characters for optimal display");
        }

        if (request.canonicalUrl() == null || request.canonicalUrl().isBlank()) {
            warnings.add("canonicalUrl is not set; one will be generated automatically");
        }

        if (request.ogImageUrl() == null || request.ogImageUrl().isBlank()) {
            warnings.add("ogImageUrl is missing; social shares will not display an image");
        }

        if (request.metaKeywords() == null || request.metaKeywords().isBlank()) {
            warnings.add("metaKeywords is missing");
        }

        return new SeoValidationResponse(errors.isEmpty(), errors, warnings);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDuplicate(SeoEntityType entityType, UUID entityId, String urlPath, UUID excludingId) {
        boolean entityDuplicate = entityType != null && entityId != null
                && seoMetadataRepository.findByEntityTypeAndEntityId(entityType, entityId)
                        .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                        .isPresent();

        boolean urlPathDuplicate = urlPath != null
                && seoMetadataRepository.findByUrlPath(urlPath)
                        .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                        .isPresent();

        return entityDuplicate || urlPathDuplicate;
    }

    @Override
    @Transactional(readOnly = true)
    public String generateSlug(SeoEntityType entityType, UUID entityId, String titleOverride) {
        if (entityType == SeoEntityType.CUSTOM_PAGE) {
            String base = SlugUtil.toSlug(titleOverride != null ? titleOverride : "");
            if (base.isBlank()) {
                throw new InvalidSeoMetadataException(List.of("A title is required to generate a slug for a CUSTOM_PAGE"));
            }
            return generateUniquePath("/" + base, base);
        }

        ResolvedEntity entity = resolveEntity(entityType, entityId);
        String base = titleOverride != null && !titleOverride.isBlank()
                ? SlugUtil.toSlug(titleOverride)
                : entity.slug();
        String prefix = pathPrefixFor(entityType);
        return generateUniquePath(prefix + "/" + base, base, prefix);
    }

    @Override
    @Transactional(readOnly = true)
    public String generateCanonicalUrl(String urlPath) {
        if (urlPath == null || urlPath.isBlank()) {
            return urlPath;
        }
        String baseUrl = normalizedBaseUrl();
        return baseUrl.isEmpty() ? urlPath : baseUrl + urlPath;
    }

    // Returns a type that varies with the linked entity (Product/Article/
    // CollectionPage/Organization/WebPage) - all of it is still just JSON-LD
    // meant to be embedded verbatim in a <script type="application/ld+json">
    // tag, so a single polymorphic return beats forcing every shape through one
    // artificial common record.
    @Override
    @Transactional(readOnly = true)
    public Object generateSchemaOrg(UUID metadataId) {
        SeoMetadata metadata = findMetadataOrThrow(metadataId);
        return switch (metadata.getEntityType()) {
            case PRODUCT -> buildProductSchema(metadata);
            case CATEGORY -> buildCategorySchema(metadata);
            case BRAND -> buildBrandSchema(metadata);
            case BLOG_ARTICLE, BUYING_GUIDE, COMPARISON -> buildArticleSchema(metadata);
            case CUSTOM_PAGE -> buildCustomPageSchema(metadata);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public OpenGraphTagsResponse generateOpenGraphTags(UUID metadataId) {
        SeoMetadata metadata = findMetadataOrThrow(metadataId);
        String title = firstNonBlank(metadata.getOgTitle(), metadata.getMetaTitle());
        String description = firstNonBlank(metadata.getOgDescription(), metadata.getMetaDescription());
        String url = metadata.getCanonicalUrl() != null ? metadata.getCanonicalUrl() : generateCanonicalUrl(metadata.getUrlPath());
        String type = openGraphTypeFor(metadata.getEntityType());
        return new OpenGraphTagsResponse(title, description, metadata.getOgImageUrl(), url, type);
    }

    @Override
    @Transactional(readOnly = true)
    public TwitterCardTagsResponse generateTwitterCardTags(UUID metadataId) {
        SeoMetadata metadata = findMetadataOrThrow(metadataId);
        String title = firstNonBlank(metadata.getTwitterTitle(), metadata.getOgTitle(), metadata.getMetaTitle());
        String description = firstNonBlank(metadata.getTwitterDescription(), metadata.getOgDescription(), metadata.getMetaDescription());
        String image = firstNonBlank(metadata.getTwitterImageUrl(), metadata.getOgImageUrl());
        String card = isPresent(image) ? "summary_large_image" : "summary";
        return new TwitterCardTagsResponse(card, title, description, image);
    }

    // Home > [category chain, if any] > page. CUSTOM_PAGE has no backing
    // entity, so its trail is derived from the urlPath segments themselves.
    @Override
    @Transactional(readOnly = true)
    public List<BreadcrumbItem> generateBreadcrumbs(UUID metadataId) {
        SeoMetadata metadata = findMetadataOrThrow(metadataId);
        List<BreadcrumbItem> crumbs = new ArrayList<>();
        crumbs.add(new BreadcrumbItem("Home", "/"));

        if (metadata.getEntityType() == SeoEntityType.CUSTOM_PAGE) {
            crumbs.addAll(breadcrumbsFromPath(metadata.getUrlPath(), metadata.getMetaTitle()));
            return crumbs;
        }

        switch (metadata.getEntityType()) {
            case PRODUCT -> {
                Product product = productRepository.findById(metadata.getEntityId())
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
                crumbs.addAll(categoryChain(product.getCategory()));
                crumbs.add(new BreadcrumbItem(product.getName(), metadata.getUrlPath()));
            }
            case CATEGORY -> {
                Category category = categoryRepository.findById(metadata.getEntityId())
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
                crumbs.addAll(categoryChain(category.getParent()));
                crumbs.add(new BreadcrumbItem(category.getName(), metadata.getUrlPath()));
            }
            case BRAND -> {
                Brand brand = brandRepository.findById(metadata.getEntityId())
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
                crumbs.add(new BreadcrumbItem("Brands", "/brands"));
                crumbs.add(new BreadcrumbItem(brand.getName(), metadata.getUrlPath()));
            }
            case BLOG_ARTICLE -> {
                BlogArticle article = blogArticleRepository.findById(metadata.getEntityId())
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
                crumbs.add(new BreadcrumbItem("Blog", "/blog"));
                crumbs.addAll(categoryChain(article.getCategory()));
                crumbs.add(new BreadcrumbItem(article.getTitle(), metadata.getUrlPath()));
            }
            case BUYING_GUIDE -> {
                BuyingGuide guide = buyingGuideRepository.findById(metadata.getEntityId())
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
                crumbs.add(new BreadcrumbItem("Buying Guides", "/buying-guides"));
                crumbs.addAll(categoryChain(guide.getCategory()));
                crumbs.add(new BreadcrumbItem(guide.getTitle(), metadata.getUrlPath()));
            }
            case COMPARISON -> {
                Comparison comparison = comparisonRepository.findById(metadata.getEntityId())
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
                crumbs.add(new BreadcrumbItem("Comparisons", "/comparisons"));
                crumbs.addAll(categoryChain(comparison.getCategory()));
                crumbs.add(new BreadcrumbItem(comparison.getTitle(), metadata.getUrlPath()));
            }
            case CUSTOM_PAGE -> throw new IllegalStateException("CUSTOM_PAGE is handled above");
        }

        return crumbs;
    }

    // Exact-match detection (normalized whitespace/case), not fuzzy similarity -
    // identical title/description tags across pages is itself a well-defined,
    // common SEO problem worth flagging on its own.
    @Override
    @Transactional(readOnly = true)
    public List<DuplicateContentGroup> detectDuplicateMetaTags() {
        List<SeoMetadata> all = seoMetadataRepository.findAll();
        List<DuplicateContentGroup> groups = new ArrayList<>();
        groups.addAll(groupDuplicateMetadataField(all, "metaTitle", SeoMetadata::getMetaTitle));
        groups.addAll(groupDuplicateMetadataField(all, "metaDescription", SeoMetadata::getMetaDescription));
        return groups;
    }

    // Fingerprints (SHA-256 of normalized text) every content-bearing entity
    // field in one O(n) pass instead of pairwise comparison, then flags any
    // fingerprint shared by more than one entity - catches verbatim-duplicated
    // manufacturer/boilerplate copy across products, categories, brands, and
    // articles.
    @Override
    @Transactional(readOnly = true)
    public List<DuplicateContentGroup> detectDuplicateEntityContent() {
        Map<String, List<DuplicateContentItem>> byHash = new LinkedHashMap<>();
        Map<String, String> excerptByHash = new HashMap<>();

        for (Product product : productRepository.findAll()) {
            addContentEntry(byHash, excerptByHash, SeoEntityType.PRODUCT, product.getId(), product.getName(), product.getDescription());
        }
        for (Category category : categoryRepository.findAll()) {
            addContentEntry(byHash, excerptByHash, SeoEntityType.CATEGORY, category.getId(), category.getName(), category.getDescription());
        }
        for (Brand brand : brandRepository.findAll()) {
            addContentEntry(byHash, excerptByHash, SeoEntityType.BRAND, brand.getId(), brand.getName(), brand.getDescription());
        }
        for (BlogArticle article : blogArticleRepository.findAll()) {
            addContentEntry(byHash, excerptByHash, SeoEntityType.BLOG_ARTICLE, article.getId(), article.getTitle(), article.getContent());
        }
        for (BuyingGuide guide : buyingGuideRepository.findAll()) {
            addContentEntry(byHash, excerptByHash, SeoEntityType.BUYING_GUIDE, guide.getId(), guide.getTitle(), guide.getContent());
        }
        for (Comparison comparison : comparisonRepository.findAll()) {
            addContentEntry(byHash, excerptByHash, SeoEntityType.COMPARISON, comparison.getId(), comparison.getTitle(), comparison.getContent());
        }

        List<DuplicateContentGroup> groups = new ArrayList<>();
        for (Map.Entry<String, List<DuplicateContentItem>> entry : byHash.entrySet()) {
            if (entry.getValue().size() < 2) {
                continue;
            }
            groups.add(new DuplicateContentGroup("content", excerptByHash.get(entry.getKey()), entry.getValue()));
        }
        return groups;
    }

    // Distinct from generateAiSeo: that method returns a raw suggestion for
    // manual review without touching the metadata record. This regenerates
    // against an existing SeoMetadata row and - only if the AI response follows
    // the requested "Title: .../Description: ..." format - applies and
    // persists it directly, so it's safe to call unattended.
    @Override
    public SeoAiOptimizationResponse optimizeWithAi(UUID metadataId, UUID aiProviderId, UUID requestedByUserId) {
        SeoMetadata metadata = findMetadataOrThrow(metadataId);
        if (metadata.getEntityType() == SeoEntityType.CUSTOM_PAGE) {
            throw new InvalidSeoMetadataException(
                    List.of("AI SEO optimization requires a source entity and is not supported for CUSTOM_PAGE"));
        }

        ResolvedEntity entity = resolveEntity(metadata.getEntityType(), metadata.getEntityId());
        String prompt = buildOptimizationPrompt(metadata.getEntityType(), entity);

        AiGenerateContentRequest generateRequest =
                new AiGenerateContentRequest(AiContentType.SEO_META, metadata.getEntityId(), prompt, aiProviderId);
        AiGenerationRequestResponse generation = aiService.generateContent(generateRequest, requestedByUserId);

        boolean applied = false;
        if (generation.status() == AiGenerationStatus.COMPLETED && generation.generatedContent() != null) {
            String title = extractFirstMatch(AI_TITLE_PATTERN, generation.generatedContent());
            String description = extractFirstMatch(AI_DESCRIPTION_PATTERN, generation.generatedContent());
            if (title != null && description != null) {
                metadata.setMetaTitle(truncate(title, 70));
                metadata.setMetaDescription(truncate(description, 160));
                seoMetadataRepository.save(metadata);
                applied = true;
            }
        }

        return new SeoAiOptimizationResponse(generation, applied, seoMetadataMapper.toResponse(metadata));
    }

    private String resolveUrlPathForCreate(SeoMetadataRequest request) {
        if (request.urlPath() != null && !request.urlPath().isBlank()) {
            return normalizeUrlPath(request.urlPath());
        }
        return generateSlug(request.entityType(), request.entityId(), null);
    }

    private String normalizeUrlPath(String urlPath) {
        String trimmed = urlPath.trim();
        return trimmed.startsWith("/") ? trimmed : "/" + trimmed;
    }

    private String generateUniquePath(String initialPath, String baseSlug) {
        return generateUniquePath(initialPath, baseSlug, null);
    }

    private String generateUniquePath(String initialPath, String baseSlug, String prefix) {
        String candidatePath = initialPath;
        int suffix = 2;
        while (seoMetadataRepository.existsByUrlPath(candidatePath)) {
            String candidateSlug = baseSlug + "-" + suffix++;
            candidatePath = prefix != null ? prefix + "/" + candidateSlug : "/" + candidateSlug;
        }
        return candidatePath;
    }

    private String pathPrefixFor(SeoEntityType entityType) {
        return switch (entityType) {
            case PRODUCT -> "/products";
            case CATEGORY -> "/categories";
            case BRAND -> "/brands";
            case BLOG_ARTICLE -> "/blog";
            case BUYING_GUIDE -> "/buying-guides";
            case COMPARISON -> "/comparisons";
            case CUSTOM_PAGE -> throw new IllegalArgumentException("CUSTOM_PAGE has no path prefix");
        };
    }

    private ResolvedEntity resolveEntity(SeoEntityType entityType, UUID entityId) {
        return switch (entityType) {
            case PRODUCT -> {
                Product product = productRepository.findById(entityId)
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(entityType, entityId));
                yield new ResolvedEntity(product.getName(), product.getSlug(),
                        product.getShortDescription() != null ? product.getShortDescription() : product.getDescription());
            }
            case CATEGORY -> {
                Category category = categoryRepository.findById(entityId)
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(entityType, entityId));
                yield new ResolvedEntity(category.getName(), category.getSlug(), category.getDescription());
            }
            case BRAND -> {
                Brand brand = brandRepository.findById(entityId)
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(entityType, entityId));
                yield new ResolvedEntity(brand.getName(), brand.getSlug(), brand.getDescription());
            }
            case BLOG_ARTICLE -> {
                BlogArticle article = blogArticleRepository.findById(entityId)
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(entityType, entityId));
                yield new ResolvedEntity(article.getTitle(), article.getSlug(),
                        article.getExcerpt() != null ? article.getExcerpt() : article.getContent());
            }
            case BUYING_GUIDE -> {
                BuyingGuide guide = buyingGuideRepository.findById(entityId)
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(entityType, entityId));
                yield new ResolvedEntity(guide.getTitle(), guide.getSlug(),
                        guide.getExcerpt() != null ? guide.getExcerpt() : guide.getContent());
            }
            case COMPARISON -> {
                Comparison comparison = comparisonRepository.findById(entityId)
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(entityType, entityId));
                yield new ResolvedEntity(comparison.getTitle(), comparison.getSlug(),
                        comparison.getExcerpt() != null ? comparison.getExcerpt() : comparison.getContent());
            }
            case CUSTOM_PAGE -> throw new IllegalArgumentException("CUSTOM_PAGE has no backing entity to resolve");
        };
    }

    private String buildAiSeoPrompt(SeoEntityType entityType, ResolvedEntity entity) {
        String description = entity.description();
        String truncated = description != null && description.length() > SEO_PROMPT_CONTENT_LIMIT
                ? description.substring(0, SEO_PROMPT_CONTENT_LIMIT) + "..."
                : description;

        return """
                Generate SEO metadata (a meta title under 60 characters and a meta description under 155 \
                characters) for the following %s page.

                Title: %s
                Description: %s
                """.formatted(
                entityType.name().toLowerCase().replace('_', ' '),
                entity.title(),
                truncated != null ? truncated : "");
    }

    private SeoCheckItem lengthCheck(String rule, String value, int min, int max, int weight) {
        boolean passed = value != null && !value.isBlank() && value.length() >= min && value.length() <= max;
        String message = passed
                ? rule + " length is within the optimal range"
                : rule + " is missing or outside the optimal " + min + "-" + max + " character range";
        return new SeoCheckItem(rule, passed, weight, message);
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    private String gradeFor(int score) {
        if (score >= 90) {
            return "A";
        }
        if (score >= 75) {
            return "B";
        }
        if (score >= 60) {
            return "C";
        }
        if (score >= 40) {
            return "D";
        }
        return "F";
    }

    private String normalizedBaseUrl() {
        String baseUrl = seoProperties.baseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            return "";
        }
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    private String escapeXml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private SeoMetadata findMetadataOrThrow(UUID id) {
        return seoMetadataRepository.findById(id)
                .orElseThrow(() -> new SeoMetadataNotFoundException(id));
    }

    private SchemaOrgProductResponse buildProductSchema(SeoMetadata metadata) {
        Product product = productRepository.findById(metadata.getEntityId())
                .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));

        String description = isPresent(metadata.getMetaDescription())
                ? metadata.getMetaDescription()
                : product.getShortDescription() != null ? product.getShortDescription() : product.getDescription();
        String image = isPresent(metadata.getOgImageUrl()) ? metadata.getOgImageUrl() : product.getImageUrl();
        SchemaOrgBrand brand = product.getBrand() != null ? new SchemaOrgBrand("Brand", product.getBrand().getName()) : null;

        BigDecimal price = product.getDiscountPrice() != null ? product.getDiscountPrice() : product.getPrice();
        String availability = product.isActive() && product.isPublished()
                ? "https://schema.org/InStock"
                : "https://schema.org/OutOfStock";
        // Product has no currency field yet - USD is a placeholder until multi-currency support exists
        // (mirrors ComparisonServiceImpl.generateProductComparisonSchema).
        SchemaOrgOffer offers = price != null ? new SchemaOrgOffer("Offer", price.toString(), "USD", availability) : null;

        return new SchemaOrgProductResponse("https://schema.org", "Product",
                product.getName(), description, image, product.getSku(), brand, offers);
    }

    private SchemaOrgWebPageResponse buildCategorySchema(SeoMetadata metadata) {
        Category category = categoryRepository.findById(metadata.getEntityId())
                .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
        String description = isPresent(metadata.getMetaDescription()) ? metadata.getMetaDescription() : category.getDescription();
        String url = metadata.getCanonicalUrl() != null ? metadata.getCanonicalUrl() : generateCanonicalUrl(metadata.getUrlPath());
        return new SchemaOrgWebPageResponse("https://schema.org", "CollectionPage", category.getName(), description, url);
    }

    private SchemaOrgWebPageResponse buildBrandSchema(SeoMetadata metadata) {
        Brand brand = brandRepository.findById(metadata.getEntityId())
                .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
        String description = isPresent(metadata.getMetaDescription()) ? metadata.getMetaDescription() : brand.getDescription();
        String url = metadata.getCanonicalUrl() != null ? metadata.getCanonicalUrl() : generateCanonicalUrl(metadata.getUrlPath());
        return new SchemaOrgWebPageResponse("https://schema.org", "Organization", brand.getName(), description, url);
    }

    private SchemaOrgWebPageResponse buildCustomPageSchema(SeoMetadata metadata) {
        String url = metadata.getCanonicalUrl() != null ? metadata.getCanonicalUrl() : generateCanonicalUrl(metadata.getUrlPath());
        return new SchemaOrgWebPageResponse("https://schema.org", "WebPage", metadata.getMetaTitle(), metadata.getMetaDescription(), url);
    }

    // BLOG_ARTICLE/BUYING_GUIDE/COMPARISON are unrelated Java types but share
    // an identical field shape (title/excerpt/content/image/author/publishedAt)
    // - pulled into local variables once so a single Article builder covers all three.
    private SchemaOrgArticleResponse buildArticleSchema(SeoMetadata metadata) {
        String title;
        String excerpt;
        String content;
        String imageUrl;
        User author;
        Instant publishedAt;
        Instant updatedAt;

        switch (metadata.getEntityType()) {
            case BLOG_ARTICLE -> {
                BlogArticle article = blogArticleRepository.findById(metadata.getEntityId())
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
                title = article.getTitle();
                excerpt = article.getExcerpt();
                content = article.getContent();
                imageUrl = article.getFeaturedImageUrl();
                author = article.getAuthor();
                publishedAt = article.getPublishedAt();
                updatedAt = article.getUpdatedAt();
            }
            case BUYING_GUIDE -> {
                BuyingGuide guide = buyingGuideRepository.findById(metadata.getEntityId())
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
                title = guide.getTitle();
                excerpt = guide.getExcerpt();
                content = guide.getContent();
                imageUrl = guide.getFeaturedImageUrl();
                author = guide.getAuthor();
                publishedAt = guide.getPublishedAt();
                updatedAt = guide.getUpdatedAt();
            }
            case COMPARISON -> {
                Comparison comparison = comparisonRepository.findById(metadata.getEntityId())
                        .orElseThrow(() -> new SeoEntityReferenceNotFoundException(metadata.getEntityType(), metadata.getEntityId()));
                title = comparison.getTitle();
                excerpt = comparison.getExcerpt();
                content = comparison.getContent();
                imageUrl = comparison.getFeaturedImageUrl();
                author = comparison.getAuthor();
                publishedAt = comparison.getPublishedAt();
                updatedAt = comparison.getUpdatedAt();
            }
            default -> throw new IllegalStateException("Unsupported entity type for article schema: " + metadata.getEntityType());
        }

        String description = isPresent(metadata.getMetaDescription())
                ? metadata.getMetaDescription()
                : isPresent(excerpt) ? excerpt : truncate(content, 300);
        String image = isPresent(metadata.getOgImageUrl()) ? metadata.getOgImageUrl() : imageUrl;
        SchemaOrgAuthor authorSchema = author != null
                ? new SchemaOrgAuthor("Person", author.getFirstName() + " " + author.getLastName())
                : null;

        return new SchemaOrgArticleResponse("https://schema.org", "Article", title, description, image, authorSchema,
                publishedAt != null ? publishedAt.toString() : null,
                updatedAt != null ? updatedAt.toString() : null);
    }

    private String openGraphTypeFor(SeoEntityType entityType) {
        return switch (entityType) {
            case PRODUCT -> "product";
            case BLOG_ARTICLE, BUYING_GUIDE, COMPARISON -> "article";
            case CATEGORY, BRAND, CUSTOM_PAGE -> "website";
        };
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (isPresent(value)) {
                return value;
            }
        }
        return null;
    }

    // Root-to-leaf, excluding the entity's own crumb (callers append that
    // themselves) - Category.parent is walked until null, then reversed.
    private List<BreadcrumbItem> categoryChain(Category category) {
        List<BreadcrumbItem> chain = new ArrayList<>();
        Category current = category;
        while (current != null) {
            chain.add(new BreadcrumbItem(current.getName(), "/categories/" + current.getSlug()));
            current = current.getParent();
        }
        Collections.reverse(chain);
        return chain;
    }

    private List<BreadcrumbItem> breadcrumbsFromPath(String urlPath, String finalLabelOverride) {
        List<BreadcrumbItem> crumbs = new ArrayList<>();
        if (urlPath == null || urlPath.isBlank() || urlPath.equals("/")) {
            return crumbs;
        }

        List<String> segments = Arrays.stream(urlPath.split("/")).filter(s -> !s.isBlank()).toList();
        StringBuilder pathSoFar = new StringBuilder();
        for (int i = 0; i < segments.size(); i++) {
            pathSoFar.append("/").append(segments.get(i));
            boolean isLast = i == segments.size() - 1;
            String label = isLast && isPresent(finalLabelOverride) ? finalLabelOverride : humanize(segments.get(i));
            crumbs.add(new BreadcrumbItem(label, pathSoFar.toString()));
        }
        return crumbs;
    }

    private String humanize(String slug) {
        String[] words = slug.replace('-', ' ').replace('_', ' ').trim().split("\\s+");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (!result.isEmpty()) {
                result.append(' ');
            }
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }

    private List<DuplicateContentGroup> groupDuplicateMetadataField(List<SeoMetadata> all, String field,
                                                                      Function<SeoMetadata, String> extractor) {
        Map<String, List<SeoMetadata>> byValue = new LinkedHashMap<>();
        for (SeoMetadata metadata : all) {
            String value = extractor.apply(metadata);
            if (!isPresent(value)) {
                continue;
            }
            byValue.computeIfAbsent(normalize(value), k -> new ArrayList<>()).add(metadata);
        }

        List<DuplicateContentGroup> groups = new ArrayList<>();
        for (List<SeoMetadata> duplicates : byValue.values()) {
            if (duplicates.size() < 2) {
                continue;
            }
            List<DuplicateContentItem> items = duplicates.stream()
                    .map(m -> new DuplicateContentItem(m.getEntityType(), m.getEntityId(), extractor.apply(m), m.getUrlPath()))
                    .toList();
            groups.add(new DuplicateContentGroup(field, extractor.apply(duplicates.get(0)), items));
        }
        return groups;
    }

    private void addContentEntry(Map<String, List<DuplicateContentItem>> byHash, Map<String, String> excerptByHash,
                                  SeoEntityType entityType, UUID entityId, String label, String content) {
        if (!isPresent(content)) {
            return;
        }
        String hash = hashNormalized(content);
        excerptByHash.putIfAbsent(hash, truncate(content, 200));
        String urlPath = seoMetadataRepository.findByEntityTypeAndEntityId(entityType, entityId)
                .map(SeoMetadata::getUrlPath)
                .orElse(null);
        byHash.computeIfAbsent(hash, k -> new ArrayList<>()).add(new DuplicateContentItem(entityType, entityId, label, urlPath));
    }

    private String normalize(String value) {
        return value.trim().toLowerCase().replaceAll("\\s+", " ");
    }

    private String hashNormalized(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(normalize(value).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }

    private String buildOptimizationPrompt(SeoEntityType entityType, ResolvedEntity entity) {
        String description = entity.description();
        String truncated = description != null && description.length() > SEO_PROMPT_CONTENT_LIMIT
                ? description.substring(0, SEO_PROMPT_CONTENT_LIMIT) + "..."
                : description;

        return """
                Generate optimized SEO metadata (a meta title under 60 characters and a meta description under \
                155 characters) for the following %s page.

                Page title: %s
                Page description: %s

                Respond with exactly two lines and no other text:
                Title: <the optimized meta title>
                Description: <the optimized meta description>
                """.formatted(
                entityType.name().toLowerCase().replace('_', ' '),
                entity.title(),
                truncated != null ? truncated : "");
    }

    private String extractFirstMatch(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            String value = matcher.group(1).trim();
            return value.isBlank() ? null : value;
        }
        return null;
    }

    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    private record ResolvedEntity(String title, String slug, String description) {
    }
}
