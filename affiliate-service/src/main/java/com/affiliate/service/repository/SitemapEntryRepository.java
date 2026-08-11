package com.affiliate.service.repository;

import com.affiliate.service.entity.SitemapEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SitemapEntryRepository extends JpaRepository<SitemapEntry, UUID> {

    Optional<SitemapEntry> findByUrlPath(String urlPath);

    boolean existsByUrlPath(String urlPath);

    List<SitemapEntry> findByActiveTrueOrderByUrlPathAsc();
}
