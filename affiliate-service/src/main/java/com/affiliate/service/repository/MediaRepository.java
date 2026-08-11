package com.affiliate.service.repository;

import com.affiliate.service.dto.response.ModuleUsageBreakdown;
import com.affiliate.service.dto.response.ProviderUsageBreakdown;
import com.affiliate.service.dto.response.StorageCountAndSize;
import com.affiliate.service.entity.Media;
import com.affiliate.service.entity.MediaModuleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MediaRepository extends JpaRepository<Media, Long>, JpaSpecificationExecutor<Media> {

    Optional<Media> findByUuid(UUID uuid);

    boolean existsByUuid(UUID uuid);

    List<Media> findByModuleTypeAndReferenceIdAndDeletedFalse(MediaModuleType moduleType, UUID referenceId);

    Page<Media> findByFolderIdAndDeletedFalse(Long folderId, Pageable pageable);

    Page<Media> findByDeletedFalse(Pageable pageable);

    Page<Media> findByDeletedTrue(Pageable pageable);

    // Duplicate File Detection
    Optional<Media> findFirstByChecksumAndDeletedFalse(String checksum);

    List<Media> findByChecksumOrderByCreatedAtAsc(String checksum);

    @Query("SELECT m.checksum FROM Media m WHERE m.checksum IS NOT NULL AND m.deleted = false "
            + "GROUP BY m.checksum HAVING COUNT(m) > 1")
    List<String> findDuplicateChecksums();

    // Media Cleanup Scheduler
    List<Media> findByDeletedTrueAndDeletedAtBefore(Instant cutoff);

    // Storage Usage Statistics - aggregated in the database, not by loading
    // every row into application memory.
    @Query("SELECT new com.affiliate.service.dto.response.StorageCountAndSize(COUNT(m), COALESCE(SUM(m.fileSize), 0)) "
            + "FROM Media m WHERE m.deleted = false")
    StorageCountAndSize getActiveUsage();

    @Query("SELECT new com.affiliate.service.dto.response.StorageCountAndSize(COUNT(m), COALESCE(SUM(m.fileSize), 0)) "
            + "FROM Media m WHERE m.deleted = true")
    StorageCountAndSize getDeletedUsage();

    @Query("SELECT new com.affiliate.service.dto.response.ModuleUsageBreakdown(m.moduleType, COUNT(m), COALESCE(SUM(m.fileSize), 0)) "
            + "FROM Media m WHERE m.deleted = false GROUP BY m.moduleType")
    List<ModuleUsageBreakdown> getActiveUsageByModuleType();

    @Query("SELECT new com.affiliate.service.dto.response.ProviderUsageBreakdown(m.storageProvider, COUNT(m), COALESCE(SUM(m.fileSize), 0)) "
            + "FROM Media m WHERE m.deleted = false GROUP BY m.storageProvider")
    List<ProviderUsageBreakdown> getActiveUsageByStorageProvider();
}
