package com.affiliate.service.repository;

import com.affiliate.service.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BannerRepository extends JpaRepository<Banner, UUID> {

    List<Banner> findAllByOrderByDisplayOrderAsc();

    List<Banner> findByActiveTrueOrderByDisplayOrderAsc();
}
