package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ComparisonAttributeResponse;
import com.affiliate.service.dto.response.ComparisonAttributeValueResponse;
import com.affiliate.service.dto.response.ComparisonProductResponse;
import com.affiliate.service.dto.response.ComparisonResponse;
import com.affiliate.service.dto.response.TagResponse;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonAttribute;
import com.affiliate.service.entity.ComparisonAttributeValue;
import com.affiliate.service.entity.ComparisonProduct;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.User;
import com.affiliate.service.util.ReadingTimeCalculator;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class ComparisonMapper {

    public ComparisonResponse toResponse(Comparison comparison, List<ComparisonProduct> products,
                                          List<ComparisonAttribute> attributes,
                                          List<ComparisonAttributeValue> attributeValues,
                                          ComparisonProduct winner) {
        Category category = comparison.getCategory();
        User author = comparison.getAuthor();

        List<TagResponse> tags = comparison.getTags().stream()
                .map(tag -> new TagResponse(tag.getId(), tag.getName(), tag.getSlug(), tag.getDescription()))
                .sorted(Comparator.comparing(TagResponse::name))
                .toList();

        List<ComparisonProductResponse> productResponses = products.stream()
                .map(this::toProductResponse)
                .toList();

        List<ComparisonAttributeResponse> attributeResponses = attributes.stream()
                .map(attribute -> toAttributeResponse(attribute, attributeValues))
                .toList();

        Product winnerProduct = winner != null ? winner.getProduct() : null;

        return new ComparisonResponse(
                comparison.getId(),
                comparison.getTitle(),
                comparison.getSlug(),
                comparison.getExcerpt(),
                comparison.getContent(),
                comparison.getFeaturedImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                author != null ? author.getId() : null,
                author != null ? author.getFirstName() + " " + author.getLastName() : null,
                tags,
                productResponses,
                attributeResponses,
                winnerProduct != null ? winnerProduct.getId() : null,
                winnerProduct != null ? winnerProduct.getName() : null,
                comparison.getStatus(),
                comparison.getPublishedAt(),
                comparison.getScheduledPublishAt(),
                comparison.isFeatured(),
                comparison.isAiGenerated(),
                comparison.getViewCount(),
                ReadingTimeCalculator.calculateMinutes(comparison.getContent()),
                comparison.getCreatedAt(),
                comparison.getUpdatedAt()
        );
    }

    public ComparisonProductResponse toProductResponse(ComparisonProduct item) {
        Product product = item.getProduct();

        return new ComparisonProductResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getImageUrl(),
                product.getPrice(),
                item.getDisplayOrder(),
                item.getHighlightLabel(),
                item.getNote(),
                item.getBadge(),
                item.getOverallScore(),
                item.getPerformanceScore(),
                item.getComfortScore(),
                item.getDurabilityScore(),
                item.getDesignScore(),
                item.getValueScore()
        );
    }

    public ComparisonAttributeResponse toAttributeResponse(ComparisonAttribute attribute,
                                                            List<ComparisonAttributeValue> attributeValues) {
        List<ComparisonAttributeValueResponse> values = attributeValues.stream()
                .filter(value -> value.getComparisonAttribute().getId().equals(attribute.getId()))
                .map(this::toAttributeValueResponse)
                .toList();

        return new ComparisonAttributeResponse(
                attribute.getId(),
                attribute.getComparison().getId(),
                attribute.getName(),
                attribute.getDisplayOrder(),
                values
        );
    }

    public ComparisonAttributeValueResponse toAttributeValueResponse(ComparisonAttributeValue value) {
        return new ComparisonAttributeValueResponse(
                value.getId(),
                value.getComparisonProduct().getId(),
                value.getValue()
        );
    }
}
