package com.affiliate.service.entity;

import com.affiliate.service.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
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
@Table(name = "products", uniqueConstraints = {
        @UniqueConstraint(name = "uk_products_slug", columnNames = "slug"),
        @UniqueConstraint(name = "uk_products_sku", columnNames = "sku")
})
@SQLRestriction("deleted_at IS NULL")
public class Product extends BaseEntity {

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "slug", nullable = false, length = 220)
    private String slug;

    @Column(name = "short_description", length = 500)
    private String shortDescription;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "sku", length = 100)
    private String sku;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "discount_price", precision = 12, scale = 2)
    private BigDecimal discountPrice;

    @Column(name = "affiliate_url", nullable = false, length = 1000)
    private String affiliateUrl;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    private Brand brand;

    @Column(name = "rating", precision = 2, scale = 1)
    private BigDecimal rating;

    // Admin-set count, same nature as `rating` above - there is no review
    // submission flow yet, so this isn't computed from real review rows.
    @Builder.Default
    @Column(name = "review_count", nullable = false)
    private int reviewCount = 0;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Builder.Default
    @Column(name = "is_featured", nullable = false)
    private boolean featured = false;

    // Admin-curated flag, same pattern as `featured` - there is no sales/order
    // tracking in this system to compute an actual best-seller ranking from.
    @Builder.Default
    @Column(name = "is_best_seller", nullable = false)
    private boolean bestSeller = false;

    // Admin-curated flag, same pattern as `featured`/`bestSeller` - there is
    // no click/view analytics yet to compute real trending status from.
    @Builder.Default
    @Column(name = "is_trending", nullable = false)
    private boolean trending = false;

    @Builder.Default
    @Column(name = "is_published", nullable = false)
    private boolean published = false;

    // Read-only, computed by the database - lets sort=discount work as a
    // plain ORDER BY without loading every row into memory to compute it.
    @Formula("CASE WHEN discount_price IS NOT NULL AND discount_price < price "
            + "THEN ROUND((price - discount_price) / price * 100) ELSE 0 END")
    private Integer discountPercent;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "product_tags",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "product_related",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "related_product_id")
    )
    private Set<Product> relatedProducts = new HashSet<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "product_cross_sell",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "cross_sell_product_id")
    )
    private Set<Product> crossSellProducts = new HashSet<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "product_up_sell",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "up_sell_product_id")
    )
    private Set<Product> upSellProducts = new HashSet<>();

    public void addTag(Tag tag) {
        this.tags.add(tag);
    }

    public void removeTag(Tag tag) {
        this.tags.remove(tag);
    }

    public void addRelatedProduct(Product relatedProduct) {
        this.relatedProducts.add(relatedProduct);
    }

    public void removeRelatedProduct(Product relatedProduct) {
        this.relatedProducts.remove(relatedProduct);
    }

    public void addCrossSellProduct(Product crossSellProduct) {
        this.crossSellProducts.add(crossSellProduct);
    }

    public void removeCrossSellProduct(Product crossSellProduct) {
        this.crossSellProducts.remove(crossSellProduct);
    }

    public void addUpSellProduct(Product upSellProduct) {
        this.upSellProducts.add(upSellProduct);
    }

    public void removeUpSellProduct(Product upSellProduct) {
        this.upSellProducts.remove(upSellProduct);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return slug != null && slug.equalsIgnoreCase(product.slug);
    }

    @Override
    public int hashCode() {
        return Objects.hash(slug == null ? null : slug.toLowerCase());
    }

    @Override
    public String toString() {
        return "Product{id=%s, name=%s, slug=%s, active=%s}".formatted(getId(), name, slug, active);
    }
}
