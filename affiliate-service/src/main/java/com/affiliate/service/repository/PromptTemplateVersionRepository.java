package com.affiliate.service.repository;

import com.affiliate.service.entity.PromptTemplateVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PromptTemplateVersionRepository extends JpaRepository<PromptTemplateVersion, UUID> {

    List<PromptTemplateVersion> findByPromptTemplateIdOrderByVersionNumberDesc(UUID promptTemplateId);

    Optional<PromptTemplateVersion> findByPromptTemplateIdAndVersionNumber(UUID promptTemplateId, int versionNumber);
}
