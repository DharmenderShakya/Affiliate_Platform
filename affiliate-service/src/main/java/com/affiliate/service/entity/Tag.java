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
@Table(name = "tags", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tags_name", columnNames = "name"),
        @UniqueConstraint(name = "uk_tags_slug", columnNames = "slug")
})
public class Tag extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "slug", nullable = false, length = 120)
    private String slug;

    @Column(name = "description", length = 500)
    private String description;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tag tag)) return false;
        return slug != null && slug.equalsIgnoreCase(tag.slug);
    }

    @Override
    public int hashCode() {
        return Objects.hash(slug == null ? null : slug.toLowerCase());
    }

    @Override
    public String toString() {
        return "Tag{id=%s, name=%s, slug=%s}".formatted(getId(), name, slug);
    }
}
