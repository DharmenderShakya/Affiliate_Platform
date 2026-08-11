package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * One block in a category's page-builder layout. A single flat shape
 * covers every section type (only the fields relevant to that type are
 * populated) - list-bearing types (FEATURED_PRODUCTS, POPULAR_BRANDS,
 * LATEST_BLOGS, etc.) don't store their items here at all; those are
 * resolved dynamically at read time from the category's real product/
 * content data - see CategoryPageServiceImpl.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "category_page_sections")
public class CategoryPageSection extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(name = "section_type", nullable = false, length = 30)
    private CategoryPageSectionType sectionType;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "subtitle", length = 500)
    private String subtitle;

    // HERO_BANNER only
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "cta_text", length = 60)
    private String ctaText;

    @Column(name = "cta_link", length = 500)
    private String ctaLink;

    // SEO_CONTENT only
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    // List-bearing types only - how many items to resolve (falls back to a per-type default when null)
    @Column(name = "item_limit")
    private Integer itemLimit;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CategoryPageSection that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "CategoryPageSection{id=%s, sectionType=%s, displayOrder=%s}".formatted(getId(), sectionType, displayOrder);
    }
}
