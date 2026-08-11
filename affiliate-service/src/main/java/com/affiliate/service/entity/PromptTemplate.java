package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "prompt_templates", uniqueConstraints = @UniqueConstraint(name = "uk_prompt_templates_name", columnNames = "name"))
public class PromptTemplate extends BaseEntity {

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_type", nullable = false, length = 50)
    private AiContentType contentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type", length = 50)
    private AiProviderType providerType;

    @Column(name = "description", length = 1000)
    private String description;

    @Builder.Default
    @Column(name = "current_version_number", nullable = false)
    private int currentVersionNumber = 1;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Builder.Default
    @Column(name = "is_default", nullable = false)
    private boolean defaultTemplate = false;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PromptTemplate that)) return false;
        return name != null && name.equalsIgnoreCase(that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name == null ? null : name.toLowerCase());
    }

    @Override
    public String toString() {
        return "PromptTemplate{id=%s, name=%s, contentType=%s, providerType=%s, active=%s}"
                .formatted(getId(), name, contentType, providerType, active);
    }
}
