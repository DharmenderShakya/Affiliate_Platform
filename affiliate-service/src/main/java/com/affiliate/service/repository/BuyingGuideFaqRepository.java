package com.affiliate.service.repository;

import com.affiliate.service.entity.BuyingGuideFaq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BuyingGuideFaqRepository extends JpaRepository<BuyingGuideFaq, UUID> {

    List<BuyingGuideFaq> findByBuyingGuideIdOrderByDisplayOrderAsc(UUID buyingGuideId);
}
