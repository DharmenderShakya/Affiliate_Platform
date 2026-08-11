package com.affiliate.service.service;

import com.affiliate.service.dto.request.BlogArticleFromAiRequest;
import com.affiliate.service.dto.request.BlogArticleRequest;
import com.affiliate.service.dto.request.BlogArticleSearchRequest;
import com.affiliate.service.dto.request.BlogSchedulePublicationRequest;
import com.affiliate.service.dto.request.BlogSeoGenerationRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.BlogArticleResponse;
import com.affiliate.service.dto.response.BlogCategorySummary;
import com.affiliate.service.dto.response.BlogTagSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface BlogService {

    BlogArticleResponse create(BlogArticleRequest request, UUID authorUserId);

    BlogArticleResponse update(UUID id, BlogArticleRequest request);

    void delete(UUID id);

    BlogArticleResponse getById(UUID id);

    BlogArticleResponse getBySlug(String slug);

    Page<BlogArticleResponse> search(BlogArticleSearchRequest criteria, Pageable pageable);

    BlogArticleResponse saveDraft(UUID id, BlogArticleRequest request);

    BlogArticleResponse submitForReview(UUID id);

    BlogArticleResponse publish(UUID id);

    BlogArticleResponse schedulePublication(UUID id, BlogSchedulePublicationRequest request);

    void publishDueScheduledArticles();

    List<BlogCategorySummary> getBlogCategories();

    List<BlogTagSummary> getBlogTags();

    BlogArticleResponse assignTag(UUID articleId, UUID tagId);

    BlogArticleResponse removeTag(UUID articleId, UUID tagId);

    List<BlogArticleResponse> getRelatedArticles(UUID articleId, int limit);

    Page<BlogArticleResponse> getPopularArticles(Pageable pageable);

    Page<BlogArticleResponse> getFeaturedArticles(Pageable pageable);

    void recordView(UUID articleId);

    AiGenerationRequestResponse generateSeoMetadata(UUID articleId, BlogSeoGenerationRequest request, UUID requestedByUserId);

    BlogArticleResponse createFromAiGeneration(BlogArticleFromAiRequest request, UUID authorUserId);
}
