package com.affiliate.service.service.impl;

import com.affiliate.service.dto.response.LinkCheckResult;
import com.affiliate.service.entity.SeoEntityType;
import com.affiliate.service.repository.BrandRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.repository.SeoMetadataRepository;
import com.affiliate.service.service.LinkCheckerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

// Performs real, bounded network calls (short timeouts, HEAD with a GET
// fallback) rather than DB-only checks - this is the one SEO service whose
// job is inherently I/O-bound, so it deliberately stays outside the
// transactional SeoServiceImpl.
@Service
@RequiredArgsConstructor
@Slf4j
public class LinkCheckerServiceImpl implements LinkCheckerService {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final SeoMetadataRepository seoMetadataRepository;
    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @Override
    public LinkCheckResult checkLink(String url) {
        if (url == null || url.isBlank()) {
            return new LinkCheckResult(url, false, null, "URL is empty");
        }

        URI uri;
        try {
            uri = URI.create(url.trim());
            if (uri.getScheme() == null || !(uri.getScheme().equalsIgnoreCase("http") || uri.getScheme().equalsIgnoreCase("https"))) {
                return new LinkCheckResult(url, false, null, "Unsupported URL scheme (expected http/https)");
            }
        } catch (IllegalArgumentException ex) {
            return new LinkCheckResult(url, false, null, "Malformed URL: " + ex.getMessage());
        }

        try {
            HttpResponse<Void> response = send(uri, "HEAD");
            if (response.statusCode() == 405 || response.statusCode() == 501) {
                response = send(uri, "GET");
            }
            boolean reachable = response.statusCode() >= 200 && response.statusCode() < 400;
            return new LinkCheckResult(url, reachable, response.statusCode(),
                    reachable ? null : "Unexpected status code " + response.statusCode());
        } catch (IOException ex) {
            log.debug("Link check failed for {}: {}", url, ex.getMessage());
            return new LinkCheckResult(url, false, null, ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new LinkCheckResult(url, false, null, "Link check interrupted");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<LinkCheckResult> checkEntityLinks(SeoEntityType entityType, UUID entityId) {
        Set<String> urls = new LinkedHashSet<>();

        seoMetadataRepository.findByEntityTypeAndEntityId(entityType, entityId).ifPresent(metadata -> {
            addIfPresent(urls, metadata.getCanonicalUrl());
            addIfPresent(urls, metadata.getOgImageUrl());
            addIfPresent(urls, metadata.getTwitterImageUrl());
        });

        if (entityType == SeoEntityType.PRODUCT) {
            productRepository.findById(entityId).ifPresent(product -> {
                addIfPresent(urls, product.getAffiliateUrl());
                addIfPresent(urls, product.getImageUrl());
            });
        } else if (entityType == SeoEntityType.BRAND) {
            brandRepository.findById(entityId).ifPresent(brand -> {
                addIfPresent(urls, brand.getWebsiteUrl());
                addIfPresent(urls, brand.getLogoUrl());
                addIfPresent(urls, brand.getBannerUrl());
            });
        }

        return urls.stream().map(this::checkLink).toList();
    }

    private HttpResponse<Void> send(URI uri, String method) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .method(method, HttpRequest.BodyPublishers.noBody())
                .timeout(TIMEOUT)
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.discarding());
    }

    private void addIfPresent(Set<String> urls, String value) {
        if (value != null && !value.isBlank()) {
            urls.add(value);
        }
    }
}
