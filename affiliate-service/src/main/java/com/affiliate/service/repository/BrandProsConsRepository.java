package com.affiliate.service.repository;

import com.affiliate.service.entity.BrandProsCons;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BrandProsConsRepository extends JpaRepository<BrandProsCons, UUID> {

    List<BrandProsCons> findByBrandIdOrderByDisplayOrderAsc(UUID brandId);
}
