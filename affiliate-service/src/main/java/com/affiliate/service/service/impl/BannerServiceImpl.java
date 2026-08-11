package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BannerRequest;
import com.affiliate.service.dto.response.BannerResponse;
import com.affiliate.service.entity.Banner;
import com.affiliate.service.exception.BannerNotFoundException;
import com.affiliate.service.exception.InvalidImageUrlException;
import com.affiliate.service.mapper.BannerMapper;
import com.affiliate.service.repository.BannerRepository;
import com.affiliate.service.service.BannerService;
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
public class BannerServiceImpl implements BannerService {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".gif", ".svg", ".webp");

    private final BannerRepository bannerRepository;
    private final BannerMapper bannerMapper;

    @Override
    public BannerResponse create(BannerRequest request) {
        validateImageUrl(request.imageUrl());

        Banner banner = Banner.builder()
                .title(request.title().trim())
                .subtitle(request.subtitle())
                .imageUrl(request.imageUrl())
                .ctaText(request.ctaText())
                .ctaLink(request.ctaLink())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .active(request.active() != null ? request.active() : true)
                .build();

        return bannerMapper.toResponse(bannerRepository.save(banner));
    }

    @Override
    public BannerResponse update(UUID id, BannerRequest request) {
        Banner banner = findBannerOrThrow(id);

        validateImageUrl(request.imageUrl());

        banner.setTitle(request.title().trim());
        banner.setSubtitle(request.subtitle());
        banner.setImageUrl(request.imageUrl());
        banner.setCtaText(request.ctaText());
        banner.setCtaLink(request.ctaLink());

        if (request.displayOrder() != null) {
            banner.setDisplayOrder(request.displayOrder());
        }
        if (request.active() != null) {
            banner.setActive(request.active());
        }

        return bannerMapper.toResponse(bannerRepository.save(banner));
    }

    @Override
    public void delete(UUID id) {
        bannerRepository.delete(findBannerOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BannerResponse getById(UUID id) {
        return bannerMapper.toResponse(findBannerOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BannerResponse> getAll() {
        return bannerRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(bannerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BannerResponse> getActive() {
        return bannerRepository.findByActiveTrueOrderByDisplayOrderAsc().stream()
                .map(bannerMapper::toResponse)
                .toList();
    }

    private Banner findBannerOrThrow(UUID id) {
        return bannerRepository.findById(id)
                .orElseThrow(() -> new BannerNotFoundException(id));
    }

    // Beyond the @URL format check already applied on the DTO, confirm the
    // URL actually points at a recognized image file - the hero slider
    // renders it directly as a background image.
    private void validateImageUrl(String url) {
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
                    "imageUrl must point to an image file (" + String.join(", ", ALLOWED_IMAGE_EXTENSIONS) + ")");
        }
    }
}
