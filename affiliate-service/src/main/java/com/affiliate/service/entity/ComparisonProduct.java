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
@Table(name = "comparison_products", uniqueConstraints = @UniqueConstraint(
        name = "uk_comparison_products_comparison_product", columnNames = {"comparison_id", "product_id"}))
public class ComparisonProduct extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comparison_id", nullable = false)
    private Comparison comparison;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Column(name = "highlight_label", length = 150)
    private String highlightLabel;

    @Column(name = "note", length = 2000)
    private String note;

    // Admin-curated special-recognition badge - separate from the
    // algorithmically-computed winner (see ComparisonServiceImpl).
    @Enumerated(EnumType.STRING)
    @Column(name = "badge", length = 30)
    private ComparisonProductBadge badge;

    @Column(name = "overall_score", precision = 3, scale = 1)
    private BigDecimal overallScore;

    @Column(name = "performance_score", precision = 3, scale = 1)
    private BigDecimal performanceScore;

    @Column(name = "comfort_score", precision = 3, scale = 1)
    private BigDecimal comfortScore;

    @Column(name = "durability_score", precision = 3, scale = 1)
    private BigDecimal durabilityScore;

    @Column(name = "design_score", precision = 3, scale = 1)
    private BigDecimal designScore;

    @Column(name = "value_score", precision = 3, scale = 1)
    private BigDecimal valueScore;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComparisonProduct that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ComparisonProduct{id=%s, displayOrder=%s, highlightLabel=%s}"
                .formatted(getId(), displayOrder, highlightLabel);
    }
}
