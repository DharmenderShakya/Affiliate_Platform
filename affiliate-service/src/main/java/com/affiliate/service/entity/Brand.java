package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "brands", uniqueConstraints = @UniqueConstraint(name = "uk_brands_slug", columnNames = "slug"))
public class Brand extends BaseEntity {

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "slug", nullable = false, length = 180)
    private String slug;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "banner_url", length = 500)
    private String bannerUrl;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "founded_year")
    private Integer foundedYear;

    @Column(name = "headquarters", length = 255)
    private String headquarters;

    // Admin-set, same nature as Product.rating - there is no review
    // aggregation system yet, so this isn't computed from real reviews.
    @Column(name = "rating", precision = 2, scale = 1)
    private BigDecimal rating;

    @Builder.Default
    @Column(name = "review_count", nullable = false)
    private int reviewCount = 0;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Brand brand)) return false;
        return slug != null && slug.equalsIgnoreCase(brand.slug);
    }

    @Override
    public int hashCode() {
        return Objects.hash(slug == null ? null : slug.toLowerCase());
    }

    @Override
    public String toString() {
        return "Brand{id=%s, name=%s, slug=%s, active=%s}".formatted(getId(), name, slug, active);
    }
}
