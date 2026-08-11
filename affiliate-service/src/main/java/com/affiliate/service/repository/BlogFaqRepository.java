package com.affiliate.service.repository;

import com.affiliate.service.entity.BlogFaq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BlogFaqRepository extends JpaRepository<BlogFaq, UUID> {

    List<BlogFaq> findByBlogArticleIdOrderByDisplayOrderAsc(UUID blogArticleId);
}
