package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "seo_metadata", uniqueConstraints = {
        @UniqueConstraint(name = "uk_seo_metadata_entity", columnNames = {"entity_type", "entity_id"}),
        @UniqueConstraint(name = "uk_seo_metadata_url_path", columnNames = "url_path")
})
public class SeoMetadata extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, length = 30)
    private SeoEntityType entityType;

    // No FK: this points at different tables depending on entityType, so
    // referential integrity is enforced in the service layer instead. Null
    // when entityType is CUSTOM_PAGE, in which case urlPath identifies the page.
    @Column(name = "entity_id")
    private UUID entityId;

    @Column(name = "url_path", length = 500)
    private String urlPath;

    @Column(name = "meta_title", length = 250)
    private String metaTitle;

    @Column(name = "meta_description", length = 500)
    private String metaDescription;

    @Column(name = "meta_keywords", length = 500)
    private String metaKeywords;

    @Column(name = "canonical_url", length = 500)
    private String canonicalUrl;

    @Builder.Default
    @Column(name = "robots_index", nullable = false)
    private boolean robotsIndex = true;

    @Builder.Default
    @Column(name = "robots_follow", nullable = false)
    private boolean robotsFollow = true;

    @Column(name = "og_title", length = 250)
    private String ogTitle;

    @Column(name = "og_description", length = 500)
    private String ogDescription;

    @Column(name = "og_image_url", length = 500)
    private String ogImageUrl;

    @Column(name = "twitter_title", length = 250)
    private String twitterTitle;

    @Column(name = "twitter_description", length = 500)
    private String twitterDescription;

    @Column(name = "twitter_image_url", length = 500)
    private String twitterImageUrl;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SeoMetadata that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "SeoMetadata{id=%s, entityType=%s, entityId=%s, urlPath=%s}"
                .formatted(getId(), entityType, entityId, urlPath);
    }
}
