package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BrandRequest;
import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.exception.BrandAlreadyExistsException;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.exception.InvalidImageUrlException;
import com.affiliate.service.mapper.BrandMapper;
import com.affiliate.service.repository.BrandRepository;
import com.affiliate.service.service.BrandService;
import com.affiliate.service.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BrandServiceImpl implements BrandService {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".gif", ".svg", ".webp");

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    @Override
    public BrandResponse create(BrandRequest request) {
        validateLogoUrl(request.logoUrl());
        validateBannerUrl(request.bannerUrl());

        String slug = resolveSlugForCreate(request);

        Brand brand = Brand.builder()
                .name(request.name().trim())
                .slug(slug)
                .description(request.description())
                .logoUrl(request.logoUrl())
                .bannerUrl(request.bannerUrl())
                .websiteUrl(request.websiteUrl())
                .country(request.country())
                .foundedYear(request.foundedYear())
                .headquarters(request.headquarters())
                .rating(request.rating())
                .reviewCount(request.reviewCount() != null ? request.reviewCount() : 0)
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .active(request.active() != null ? request.active() : true)
                .build();

        return brandMapper.toResponse(brandRepository.save(brand));
    }

    @Override
    public BrandResponse update(UUID id, BrandRequest request) {
        Brand brand = findBrandOrThrow(id);

        validateLogoUrl(request.logoUrl());
        validateBannerUrl(request.bannerUrl());

        brand.setSlug(resolveSlugForUpdate(brand, request));
        brand.setName(request.name().trim());
        brand.setDescription(request.description());
        brand.setLogoUrl(request.logoUrl());
        brand.setBannerUrl(request.bannerUrl());
        brand.setWebsiteUrl(request.websiteUrl());
        brand.setCountry(request.country());
        brand.setFoundedYear(request.foundedYear());
        brand.setHeadquarters(request.headquarters());
        brand.setRating(request.rating());

        if (request.reviewCount() != null) {
            brand.setReviewCount(request.reviewCount());
        }
        if (request.displayOrder() != null) {
            brand.setDisplayOrder(request.displayOrder());
        }
        if (request.active() != null) {
            brand.setActive(request.active());
        }

        return brandMapper.toResponse(brandRepository.save(brand));
    }

    @Override
    public void delete(UUID id) {
        brandRepository.delete(findBrandOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BrandResponse getById(UUID id) {
        return brandMapper.toResponse(findBrandOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BrandResponse getBySlug(String slug) {
        Brand brand = brandRepository.findBySlug(slug)
                .orElseThrow(() -> new BrandNotFoundException(slug));
        return brandMapper.toResponse(brand);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandResponse> getAll() {
        return brandRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(brandMapper::toResponse)
                .toList();
    }

    private Brand findBrandOrThrow(UUID id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new BrandNotFoundException(id));
    }

    private void validateLogoUrl(String logoUrl) {
        validateImageUrl(logoUrl, "logoUrl");
    }

    private void validateBannerUrl(String bannerUrl) {
        validateImageUrl(bannerUrl, "bannerUrl");
    }

    // Beyond the @URL format check already applied on the DTO, confirm the
    // URL actually points at a recognized image file - logos/banners must
    // render as images in the admin UI and storefront.
    private void validateImageUrl(String url, String fieldLabel) {
        if (url == null || url.isBlank()) {
            return;
        }

        String path = url.toLowerCase(Locale.ROOT);
        int queryIndex = path.indexOf('?');
        if (queryIndex >= 0) {
            path = path.substring(0, queryIndex);
        }

        String finalPath = path;
        boolean hasImageExtension = ALLOWED_IMAGE_EXTENSIONS.stream().anyMatch(finalPath::endsWith);
        if (!hasImageExtension) {
            throw new InvalidImageUrlException(
                    fieldLabel + " must point to an image file (" + String.join(", ", ALLOWED_IMAGE_EXTENSIONS) + ")");
        }
    }

    private String resolveSlugForCreate(BrandRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.name() : request.slug());

        if (autoGenerate) {
            return generateUniqueSlug(base, null);
        }

        if (brandRepository.existsBySlug(base)) {
            throw new BrandAlreadyExistsException(base);
        }
        return base;
    }

    private String resolveSlugForUpdate(Brand brand, BrandRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.name() : request.slug());

        if (base.equals(brand.getSlug())) {
            return base;
        }

        if (autoGenerate) {
            return generateUniqueSlug(base, brand.getId());
        }

        if (brandRepository.existsBySlug(base)) {
            throw new BrandAlreadyExistsException(base);
        }
        return base;
    }

    // Auto-generated slugs silently resolve collisions with a numeric suffix;
    // an explicitly-supplied slug that collides fails loudly instead (see
    // resolveSlugForCreate/Update), since that's an intentional user choice.
    private String generateUniqueSlug(String base, UUID excludingId) {
        String candidate = base;
        int suffix = 2;
        while (isSlugTaken(candidate, excludingId)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private boolean isSlugTaken(String slug, UUID excludingId) {
        return brandRepository.findBySlug(slug)
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .isPresent();
    }
}
