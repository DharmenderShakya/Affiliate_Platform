package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "comparison_attribute_values", uniqueConstraints = @UniqueConstraint(
        name = "uk_comparison_attribute_values_attr_product", columnNames = {"comparison_attribute_id", "comparison_product_id"}))
public class ComparisonAttributeValue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comparison_attribute_id", nullable = false)
    private ComparisonAttribute comparisonAttribute;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comparison_product_id", nullable = false)
    private ComparisonProduct comparisonProduct;

    @Column(name = "value", nullable = false, length = 500)
    private String value;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComparisonAttributeValue that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ComparisonAttributeValue{id=%s, value=%s}".formatted(getId(), value);
    }
}
