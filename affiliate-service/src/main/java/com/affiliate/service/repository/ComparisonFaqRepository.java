package com.affiliate.service.repository;

import com.affiliate.service.entity.ComparisonFaq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ComparisonFaqRepository extends JpaRepository<ComparisonFaq, UUID> {

    List<ComparisonFaq> findByComparisonIdOrderByDisplayOrderAsc(UUID comparisonId);
}
