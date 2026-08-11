package com.affiliate.service.repository;

import com.affiliate.service.entity.BuyingGuideSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BuyingGuideSectionRepository extends JpaRepository<BuyingGuideSection, UUID> {

    List<BuyingGuideSection> findByBuyingGuideIdOrderByDisplayOrderAsc(UUID buyingGuideId);
}
