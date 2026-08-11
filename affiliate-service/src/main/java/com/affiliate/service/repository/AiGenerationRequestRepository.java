package com.affiliate.service.repository;

import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationRequest;
import com.affiliate.service.entity.AiGenerationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface AiGenerationRequestRepository
        extends JpaRepository<AiGenerationRequest, UUID>, JpaSpecificationExecutor<AiGenerationRequest> {

    Page<AiGenerationRequest> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<AiGenerationRequest> findByContentTypeOrderByCreatedAtDesc(AiContentType contentType);

    List<AiGenerationRequest> findByStatusOrderByCreatedAtDesc(AiGenerationStatus status);

    List<AiGenerationRequest> findByReferenceIdOrderByCreatedAtDesc(UUID referenceId);

    Page<AiGenerationRequest> findByStatusAndRetryCountLessThanOrderByCreatedAtDesc(
            AiGenerationStatus status, int maxRetryCount, Pageable pageable);

    long countByContentTypeAndStatus(AiContentType contentType, AiGenerationStatus status);

    long countByStatus(AiGenerationStatus status);

    @Query("select coalesce(sum(r.tokensUsed), 0) from AiGenerationRequest r")
    long sumTokensUsed();

    @Query("select r.contentType as contentType, count(r) as requestCount "
            + "from AiGenerationRequest r group by r.contentType")
    List<ContentTypeCountProjection> countGroupedByContentType();

    @Query("select r.aiProvider.id as providerId, r.aiProvider.name as providerName, "
            + "count(r) as requestCount, coalesce(sum(r.tokensUsed), 0) as totalTokens "
            + "from AiGenerationRequest r where r.aiProvider is not null "
            + "group by r.aiProvider.id, r.aiProvider.name")
    List<ProviderUsageProjection> countGroupedByProvider();

    interface ContentTypeCountProjection {
        AiContentType getContentType();

        long getRequestCount();
    }

    interface ProviderUsageProjection {
        UUID getProviderId();

        String getProviderName();

        long getRequestCount();

        long getTotalTokens();
    }
}
