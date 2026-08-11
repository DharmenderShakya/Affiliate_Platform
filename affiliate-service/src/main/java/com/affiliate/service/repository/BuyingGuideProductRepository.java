package com.affiliate.service.repository;

import com.affiliate.service.entity.BuyingGuideProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BuyingGuideProductRepository extends JpaRepository<BuyingGuideProduct, UUID> {

    List<BuyingGuideProduct> findByBuyingGuideIdOrderByDisplayOrderAsc(UUID buyingGuideId);

    List<BuyingGuideProduct> findByProductIdOrderByDisplayOrderAsc(UUID productId);

    List<BuyingGuideProduct> findByProductIdInOrderByDisplayOrderAsc(List<UUID> productIds);

    boolean existsByBuyingGuideIdAndProductId(UUID buyingGuideId, UUID productId);
}
