package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/** One structured, admin-written verdict per product - a 1:1 child, not a list. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "product_expert_reviews", uniqueConstraints = @UniqueConstraint(
        name = "uk_product_expert_reviews_product", columnNames = "product_id"))
public class ProductExpertReview extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "overview", nullable = false, columnDefinition = "TEXT")
    private String overview;

    @Column(name = "performance", columnDefinition = "TEXT")
    private String performance;

    @Column(name = "comfort", columnDefinition = "TEXT")
    private String comfort;

    @Column(name = "design", columnDefinition = "TEXT")
    private String design;

    @Column(name = "build_quality", columnDefinition = "TEXT")
    private String buildQuality;

    @Column(name = "who_should_buy", columnDefinition = "TEXT")
    private String whoShouldBuy;

    @Column(name = "who_should_avoid", columnDefinition = "TEXT")
    private String whoShouldAvoid;

    @Column(name = "final_verdict", nullable = false, columnDefinition = "TEXT")
    private String finalVerdict;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductExpertReview that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ProductExpertReview{id=%s, productId=%s}".formatted(getId(), product != null ? product.getId() : null);
    }
}
