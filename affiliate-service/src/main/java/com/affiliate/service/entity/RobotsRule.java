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
@Table(name = "seo_robots_rules")
public class RobotsRule extends BaseEntity {

    @Builder.Default
    @Column(name = "user_agent", nullable = false, length = 100)
    private String userAgent = "*";

    @Enumerated(EnumType.STRING)
    @Column(name = "directive_type", nullable = false, length = 20)
    private RobotsDirectiveType directiveType;

    @Column(name = "path", nullable = false, length = 500)
    private String path;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RobotsRule that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "RobotsRule{id=%s, userAgent=%s, directiveType=%s, path=%s}"
                .formatted(getId(), userAgent, directiveType, path);
    }
}
