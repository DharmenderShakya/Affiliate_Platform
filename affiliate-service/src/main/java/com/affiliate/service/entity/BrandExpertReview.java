package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/** One structured, admin-written verdict per brand - a 1:1 child, not a list. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "brand_expert_reviews", uniqueConstraints = @UniqueConstraint(
        name = "uk_brand_expert_reviews_brand", columnNames = "brand_id"))
public class BrandExpertReview extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Column(name = "overview", nullable = false, columnDefinition = "TEXT")
    private String overview;

    @Column(name = "product_quality", columnDefinition = "TEXT")
    private String productQuality;

    @Column(name = "customer_service", columnDefinition = "TEXT")
    private String customerService;

    @Column(name = "reputation", columnDefinition = "TEXT")
    private String reputation;

    @Column(name = "value_for_money", columnDefinition = "TEXT")
    private String valueForMoney;

    @Column(name = "who_should_buy", columnDefinition = "TEXT")
    private String whoShouldBuy;

    @Column(name = "who_should_avoid", columnDefinition = "TEXT")
    private String whoShouldAvoid;

    @Column(name = "final_verdict", nullable = false, columnDefinition = "TEXT")
    private String finalVerdict;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BrandExpertReview that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "BrandExpertReview{id=%s, brandId=%s}".formatted(getId(), brand != null ? brand.getId() : null);
    }
}
