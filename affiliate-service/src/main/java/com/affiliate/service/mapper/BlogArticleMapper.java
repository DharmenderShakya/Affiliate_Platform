package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BlogArticleResponse;
import com.affiliate.service.dto.response.TagResponse;
import com.affiliate.service.entity.BlogArticle;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.User;
import com.affiliate.service.util.ReadingTimeCalculator;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class BlogArticleMapper {

    public BlogArticleResponse toResponse(BlogArticle article) {
        Category category = article.getCategory();
        User author = article.getAuthor();

        List<TagResponse> tags = article.getTags().stream()
                .map(tag -> new TagResponse(tag.getId(), tag.getName(), tag.getSlug(), tag.getDescription()))
                .sorted(Comparator.comparing(TagResponse::name))
                .toList();

        return new BlogArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getSlug(),
                article.getExcerpt(),
                article.getContent(),
                article.getFeaturedImageUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                author != null ? author.getId() : null,
                author != null ? author.getFirstName() + " " + author.getLastName() : null,
                tags,
                article.getStatus(),
                article.getPublishedAt(),
                article.getScheduledPublishAt(),
                article.isFeatured(),
                article.isAiGenerated(),
                article.getViewCount(),
                ReadingTimeCalculator.calculateMinutes(article.getContent()),
                article.getCreatedAt(),
                article.getUpdatedAt()
        );
    }
}
