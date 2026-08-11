package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/** One structured, admin-written verdict per buying guide - a 1:1 child, not a list. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "buying_guide_expert_reviews", uniqueConstraints = @UniqueConstraint(
        name = "uk_buying_guide_expert_reviews_guide", columnNames = "buying_guide_id"))
public class BuyingGuideExpertReview extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buying_guide_id", nullable = false)
    private BuyingGuide buyingGuide;

    @Column(name = "overview", nullable = false, columnDefinition = "TEXT")
    private String overview;

    @Column(name = "performance", columnDefinition = "TEXT")
    private String performance;

    @Column(name = "comfort", columnDefinition = "TEXT")
    private String comfort;

    @Column(name = "durability", columnDefinition = "TEXT")
    private String durability;

    @Column(name = "value", columnDefinition = "TEXT")
    private String value;

    @Column(name = "who_should_buy", columnDefinition = "TEXT")
    private String whoShouldBuy;

    @Column(name = "who_should_avoid", columnDefinition = "TEXT")
    private String whoShouldAvoid;

    @Column(name = "final_verdict", nullable = false, columnDefinition = "TEXT")
    private String finalVerdict;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BuyingGuideExpertReview that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "BuyingGuideExpertReview{id=%s}".formatted(getId());
    }
}
