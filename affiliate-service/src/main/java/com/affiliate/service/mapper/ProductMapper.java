package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Product;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        Category category = product.getCategory();
        Brand brand = product.getBrand();

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getShortDescription(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getDiscountPrice(),
                product.getDiscountPercent() != null ? product.getDiscountPercent() : 0,
                product.getAffiliateUrl(),
                resolveStoreName(product.getAffiliateUrl()),
                product.getImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                brand != null ? brand.getId() : null,
                brand != null ? brand.getName() : null,
                product.getRating(),
                product.getReviewCount(),
                product.getDisplayOrder(),
                product.isActive(),
                product.isFeatured(),
                product.isBestSeller(),
                product.isTrending(),
                product.isPublished(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    // Derives a human-friendly merchant name (e.g. "Amazon") from the
    // affiliate URL's domain rather than storing a separate field - keeps
    // the storefront's "Buy on X" label in sync with the actual link.
    private String resolveStoreName(String affiliateUrl) {
        if (affiliateUrl == null || affiliateUrl.isBlank()) {
            return null;
        }

        try {
            String host = new URI(affiliateUrl).getHost();
            if (host == null) {
                return null;
            }
            if (host.startsWith("www.")) {
                host = host.substring(4);
            }
            int dotIndex = host.indexOf('.');
            String label = dotIndex > 0 ? host.substring(0, dotIndex) : host;
            return label.substring(0, 1).toUpperCase(Locale.ROOT) + label.substring(1);
        } catch (URISyntaxException | IndexOutOfBoundsException e) {
            return null;
        }
    }
}
