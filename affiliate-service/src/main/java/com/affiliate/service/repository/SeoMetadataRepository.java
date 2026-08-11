package com.affiliate.service.repository;

import com.affiliate.service.entity.SeoEntityType;
import com.affiliate.service.entity.SeoMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SeoMetadataRepository extends JpaRepository<SeoMetadata, UUID> {

    Optional<SeoMetadata> findByEntityTypeAndEntityId(SeoEntityType entityType, UUID entityId);

    Optional<SeoMetadata> findByUrlPath(String urlPath);

    boolean existsByEntityTypeAndEntityId(SeoEntityType entityType, UUID entityId);

    boolean existsByUrlPath(String urlPath);
}
