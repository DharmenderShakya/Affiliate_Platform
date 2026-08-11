package com.affiliate.service.repository;

import com.affiliate.service.entity.ProductProsCons;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductProsConsRepository extends JpaRepository<ProductProsCons, UUID> {

    List<ProductProsCons> findByProductIdOrderByDisplayOrderAsc(UUID productId);
}
