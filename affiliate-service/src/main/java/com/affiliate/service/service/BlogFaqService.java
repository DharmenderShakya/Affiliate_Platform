package com.affiliate.service.service;

import com.affiliate.service.dto.request.BlogFaqRequest;
import com.affiliate.service.dto.response.BlogFaqResponse;

import java.util.List;
import java.util.UUID;

public interface BlogFaqService {

    BlogFaqResponse create(UUID blogArticleId, BlogFaqRequest request);

    BlogFaqResponse update(UUID id, BlogFaqRequest request);

    void delete(UUID id);

    List<BlogFaqResponse> getByArticle(UUID blogArticleId);
}
