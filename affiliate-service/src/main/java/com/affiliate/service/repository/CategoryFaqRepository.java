package com.affiliate.service.repository;

import com.affiliate.service.entity.CategoryFaq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoryFaqRepository extends JpaRepository<CategoryFaq, UUID> {

    List<CategoryFaq> findByCategoryIdOrderByDisplayOrderAsc(UUID categoryId);
}
