package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BlogFaqRequest;
import com.affiliate.service.dto.response.BlogFaqResponse;
import com.affiliate.service.entity.BlogArticle;
import com.affiliate.service.entity.BlogFaq;
import com.affiliate.service.exception.BlogArticleNotFoundException;
import com.affiliate.service.exception.BlogFaqNotFoundException;
import com.affiliate.service.mapper.BlogFaqMapper;
import com.affiliate.service.repository.BlogArticleRepository;
import com.affiliate.service.repository.BlogFaqRepository;
import com.affiliate.service.service.BlogFaqService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BlogFaqServiceImpl implements BlogFaqService {

    private final BlogFaqRepository repository;
    private final BlogArticleRepository blogArticleRepository;
    private final BlogFaqMapper mapper;

    @Override
    public BlogFaqResponse create(UUID blogArticleId, BlogFaqRequest request) {
        BlogArticle article = blogArticleRepository.findById(blogArticleId)
                .orElseThrow(() -> new BlogArticleNotFoundException(blogArticleId));

        BlogFaq entity = BlogFaq.builder()
                .blogArticle(article)
                .question(request.question().trim())
                .answer(request.answer().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public BlogFaqResponse update(UUID id, BlogFaqRequest request) {
        BlogFaq entity = findOrThrow(id);
        entity.setQuestion(request.question().trim());
        entity.setAnswer(request.answer().trim());
        if (request.displayOrder() != null) {
            entity.setDisplayOrder(request.displayOrder());
        }
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        repository.delete(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BlogFaqResponse> getByArticle(UUID blogArticleId) {
        return repository.findByBlogArticleIdOrderByDisplayOrderAsc(blogArticleId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private BlogFaq findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new BlogFaqNotFoundException(id));
    }
}
