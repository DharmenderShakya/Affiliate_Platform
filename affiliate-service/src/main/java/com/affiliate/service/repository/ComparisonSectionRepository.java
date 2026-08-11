package com.affiliate.service.repository;

import com.affiliate.service.entity.ComparisonSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ComparisonSectionRepository extends JpaRepository<ComparisonSection, UUID> {

    List<ComparisonSection> findByComparisonIdOrderByDisplayOrderAsc(UUID comparisonId);
}
