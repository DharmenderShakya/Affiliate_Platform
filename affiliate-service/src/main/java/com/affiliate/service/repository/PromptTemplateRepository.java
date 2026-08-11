package com.affiliate.service.repository;

import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiProviderType;
import com.affiliate.service.entity.PromptTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PromptTemplateRepository extends JpaRepository<PromptTemplate, UUID> {

    Optional<PromptTemplate> findByName(String name);

    boolean existsByName(String name);

    List<PromptTemplate> findByContentTypeOrderByNameAsc(AiContentType contentType);

    Optional<PromptTemplate> findByContentTypeAndProviderTypeAndDefaultTemplateTrue(
            AiContentType contentType, AiProviderType providerType);

    Optional<PromptTemplate> findByContentTypeAndProviderTypeIsNullAndDefaultTemplateTrue(AiContentType contentType);
}
