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
@Table(name = "ai_providers", uniqueConstraints = @UniqueConstraint(name = "uk_ai_providers_name", columnNames = "name"))
public class AiProvider extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 50)
    private AiProviderType provider;

    @Column(name = "model", nullable = false, length = 100)
    private String model;

    @Column(name = "api_key", nullable = false, length = 500)
    private String apiKey;

    @Builder.Default
    @Column(name = "max_tokens", nullable = false)
    private int maxTokens = 2048;

    @Builder.Default
    @Column(name = "temperature", nullable = false, precision = 2, scale = 1)
    private BigDecimal temperature = new BigDecimal("0.7");

    @Builder.Default
    @Column(name = "is_default", nullable = false)
    private boolean defaultProvider = false;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AiProvider that)) return false;
        return name != null && name.equalsIgnoreCase(that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name == null ? null : name.toLowerCase());
    }

    @Override
    public String toString() {
        return "AiProvider{id=%s, name=%s, provider=%s, model=%s, active=%s}"
                .formatted(getId(), name, provider, model, active);
    }
}
