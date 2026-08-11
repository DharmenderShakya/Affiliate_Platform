package com.affiliate.service.service.impl;

import com.affiliate.service.dto.response.DuplicateContentGroup;
import com.affiliate.service.dto.response.SeoAuditResponse;
import com.affiliate.service.dto.response.SeoScoreResponse;
import com.affiliate.service.entity.SeoMetadata;
import com.affiliate.service.repository.SeoMetadataRepository;
import com.affiliate.service.service.SeoAuditService;
import com.affiliate.service.service.SeoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Composes SeoService's per-record scoring and duplicate-detection into one
// site-wide report. Deliberately excludes live link checking (LinkCheckerService)
// - that involves unbounded network latency, so it stays an explicit, separate,
// per-entity action rather than something a fast synchronous audit blocks on.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeoAuditServiceImpl implements SeoAuditService {

    private static final int LOW_SCORE_THRESHOLD = 60;

    private final SeoMetadataRepository seoMetadataRepository;
    private final SeoService seoService;

    @Override
    public SeoAuditResponse performAudit() {
        List<SeoMetadata> all = seoMetadataRepository.findAll();

        int totalPages = all.size();
        int pagesMissingTitle = (int) all.stream().filter(m -> !isPresent(m.getMetaTitle())).count();
        int pagesMissingDescription = (int) all.stream().filter(m -> !isPresent(m.getMetaDescription())).count();
        int pagesMissingCanonical = (int) all.stream().filter(m -> !isPresent(m.getCanonicalUrl())).count();
        int noIndexPages = (int) all.stream().filter(m -> !m.isRobotsIndex()).count();

        List<UUID> lowScoringPageIds = new ArrayList<>();
        int scoreSum = 0;
        for (SeoMetadata metadata : all) {
            SeoScoreResponse score = seoService.calculateSeoScore(metadata.getId());
            scoreSum += score.score();
            if (score.score() < LOW_SCORE_THRESHOLD) {
                lowScoringPageIds.add(metadata.getId());
            }
        }
        int averageScore = totalPages == 0 ? 0 : Math.round((float) scoreSum / totalPages);

        List<DuplicateContentGroup> duplicateMetaTags = seoService.detectDuplicateMetaTags();
        List<DuplicateContentGroup> duplicateTitleGroups = duplicateMetaTags.stream()
                .filter(group -> group.field().equals("metaTitle"))
                .toList();
        List<DuplicateContentGroup> duplicateDescriptionGroups = duplicateMetaTags.stream()
                .filter(group -> group.field().equals("metaDescription"))
                .toList();

        return new SeoAuditResponse(totalPages, averageScore, pagesMissingTitle, pagesMissingDescription,
                pagesMissingCanonical, noIndexPages, lowScoringPageIds, duplicateTitleGroups,
                duplicateDescriptionGroups, Instant.now());
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
