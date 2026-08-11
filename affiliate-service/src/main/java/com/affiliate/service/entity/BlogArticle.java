package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "blog_articles", uniqueConstraints = @UniqueConstraint(name = "uk_blog_articles_slug", columnNames = "slug"))
public class BlogArticle extends BaseEntity {

    @Column(name = "title", nullable = false, length = 250)
    private String title;

    @Column(name = "slug", nullable = false, length = 280)
    private String slug;

    @Column(name = "excerpt", length = 500)
    private String excerpt;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "featured_image_url", length = 500)
    private String featuredImageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "blog_article_tags",
            joinColumns = @JoinColumn(name = "blog_article_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BlogArticleStatus status = BlogArticleStatus.DRAFT;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "scheduled_publish_at")
    private Instant scheduledPublishAt;

    @Builder.Default
    @Column(name = "is_featured", nullable = false)
    private boolean featured = false;

    @Builder.Default
    @Column(name = "is_ai_generated", nullable = false)
    private boolean aiGenerated = false;

    @Builder.Default
    @Column(name = "view_count", nullable = false)
    private long viewCount = 0;

    public void addTag(Tag tag) {
        this.tags.add(tag);
    }

    public void removeTag(Tag tag) {
        this.tags.remove(tag);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlogArticle that)) return false;
        return slug != null && slug.equalsIgnoreCase(that.slug);
    }

    @Override
    public int hashCode() {
        return Objects.hash(slug == null ? null : slug.toLowerCase());
    }

    @Override
    public String toString() {
        return "BlogArticle{id=%s, title=%s, slug=%s, status=%s}".formatted(getId(), title, slug, status);
    }
}
