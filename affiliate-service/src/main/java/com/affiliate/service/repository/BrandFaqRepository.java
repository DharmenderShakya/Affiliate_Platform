package com.affiliate.service.repository;

import com.affiliate.service.entity.BrandFaq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BrandFaqRepository extends JpaRepository<BrandFaq, UUID> {

    List<BrandFaq> findByBrandIdOrderByDisplayOrderAsc(UUID brandId);
}
