package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "seo_sitemap_entries", uniqueConstraints = @UniqueConstraint(name = "uk_seo_sitemap_entries_url_path", columnNames = "url_path"))
public class SitemapEntry extends BaseEntity {

    @Column(name = "url_path", nullable = false, length = 500)
    private String urlPath;

    @Builder.Default
    @Column(name = "priority", nullable = false, precision = 2, scale = 1)
    private BigDecimal priority = new BigDecimal("0.5");

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "change_frequency", nullable = false, length = 20)
    private ChangeFrequency changeFrequency = ChangeFrequency.WEEKLY;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SitemapEntry that)) return false;
        return urlPath != null && urlPath.equalsIgnoreCase(that.urlPath);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "SitemapEntry{id=%s, urlPath=%s, priority=%s, changeFrequency=%s}"
                .formatted(getId(), urlPath, priority, changeFrequency);
    }
}
