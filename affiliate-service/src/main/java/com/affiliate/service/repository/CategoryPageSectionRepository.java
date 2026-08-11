package com.affiliate.service.repository;

import com.affiliate.service.entity.CategoryPageSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoryPageSectionRepository extends JpaRepository<CategoryPageSection, UUID> {

    List<CategoryPageSection> findByCategoryIdOrderByDisplayOrderAsc(UUID categoryId);

    List<CategoryPageSection> findByCategoryIdAndActiveTrueOrderByDisplayOrderAsc(UUID categoryId);
}
