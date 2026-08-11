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
@Table(name = "buying_guide_products", uniqueConstraints = @UniqueConstraint(
        name = "uk_buying_guide_products_guide_product", columnNames = {"buying_guide_id", "product_id"}))
public class BuyingGuideProduct extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buying_guide_id", nullable = false)
    private BuyingGuide buyingGuide;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Column(name = "recommendation_label", length = 150)
    private String recommendationLabel;

    @Column(name = "note", length = 2000)
    private String note;

    // Special-recognition badge (e.g. "Editor's Choice") - separate from the
    // numeric rank, which is just displayOrder + 1.
    @Enumerated(EnumType.STRING)
    @Column(name = "badge", length = 30)
    private BuyingGuideProductBadge badge;

    @Column(name = "editor_score", precision = 3, scale = 1)
    private BigDecimal editorScore;

    @Column(name = "best_for", length = 150)
    private String bestFor;

    // Doubles as the Recommended Products card's "Key Features" and the
    // Comparison Table's "Key Feature" column - one guide-authored field.
    @Column(name = "key_feature", length = 300)
    private String keyFeature;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BuyingGuideProduct that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "BuyingGuideProduct{id=%s, displayOrder=%s, recommendationLabel=%s}"
                .formatted(getId(), displayOrder, recommendationLabel);
    }
}
