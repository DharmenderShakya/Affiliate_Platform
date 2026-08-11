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
@Table(name = "seo_redirects", uniqueConstraints = @UniqueConstraint(name = "uk_seo_redirects_source_path", columnNames = "source_path"))
public class Redirect extends BaseEntity {

    @Column(name = "source_path", nullable = false, length = 500)
    private String sourcePath;

    @Column(name = "target_path", nullable = false, length = 500)
    private String targetPath;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "redirect_type", nullable = false, length = 20)
    private RedirectType redirectType = RedirectType.PERMANENT_301;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Builder.Default
    @Column(name = "hit_count", nullable = false)
    private long hitCount = 0;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Redirect that)) return false;
        return sourcePath != null && sourcePath.equalsIgnoreCase(that.sourcePath);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Redirect{id=%s, sourcePath=%s, targetPath=%s, redirectType=%s}"
                .formatted(getId(), sourcePath, targetPath, redirectType);
    }
}
