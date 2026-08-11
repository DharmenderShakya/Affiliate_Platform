package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BuyingGuideProductResponse;
import com.affiliate.service.dto.response.BuyingGuideResponse;
import com.affiliate.service.dto.response.BuyingGuideSectionResponse;
import com.affiliate.service.dto.response.TagResponse;
import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideProduct;
import com.affiliate.service.entity.BuyingGuideSection;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.User;
import com.affiliate.service.util.ReadingTimeCalculator;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class BuyingGuideMapper {

    public BuyingGuideResponse toResponse(BuyingGuide guide, List<BuyingGuideProduct> products,
                                           List<BuyingGuideSection> sections) {
        Category category = guide.getCategory();
        User author = guide.getAuthor();

        List<TagResponse> tags = guide.getTags().stream()
                .map(tag -> new TagResponse(tag.getId(), tag.getName(), tag.getSlug(), tag.getDescription()))
                .sorted(Comparator.comparing(TagResponse::name))
                .toList();

        List<BuyingGuideProductResponse> productResponses = products.stream()
                .map(this::toProductResponse)
                .toList();

        List<BuyingGuideSectionResponse> sectionResponses = sections.stream()
                .map(this::toSectionResponse)
                .toList();

        return new BuyingGuideResponse(
                guide.getId(),
                guide.getTitle(),
                guide.getSlug(),
                guide.getExcerpt(),
                guide.getContent(),
                guide.getFeaturedImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                author != null ? author.getId() : null,
                author != null ? author.getFirstName() + " " + author.getLastName() : null,
                tags,
                productResponses,
                sectionResponses,
                guide.getStatus(),
                guide.getPublishedAt(),
                guide.getScheduledPublishAt(),
                guide.isFeatured(),
                guide.isAiGenerated(),
                guide.getViewCount(),
                ReadingTimeCalculator.calculateMinutes(guide.getContent()),
                guide.getCreatedAt(),
                guide.getUpdatedAt()
        );
    }

    public BuyingGuideProductResponse toProductResponse(BuyingGuideProduct item) {
        Product product = item.getProduct();

        return new BuyingGuideProductResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getImageUrl(),
                item.getDisplayOrder(),
                item.getRecommendationLabel(),
                item.getNote(),
                item.getBadge(),
                item.getEditorScore(),
                item.getBestFor(),
                item.getKeyFeature()
        );
    }

    public BuyingGuideSectionResponse toSectionResponse(BuyingGuideSection section) {
        return new BuyingGuideSectionResponse(
                section.getId(),
                section.getBuyingGuide().getId(),
                section.getTitle(),
                section.getContent(),
                section.getDisplayOrder()
        );
    }
}
