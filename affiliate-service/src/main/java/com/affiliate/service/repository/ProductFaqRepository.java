package com.affiliate.service.repository;

import com.affiliate.service.entity.ProductFaq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductFaqRepository extends JpaRepository<ProductFaq, UUID> {

    List<ProductFaq> findByProductIdOrderByDisplayOrderAsc(UUID productId);
}
