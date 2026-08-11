package com.affiliate.service.repository;

import com.affiliate.service.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySlug(String slug);

    Optional<Product> findBySku(String sku);

    boolean existsBySlug(String slug);

    boolean existsBySku(String sku);

    List<Product> findAllByOrderByDisplayOrderAsc();

    List<Product> findByCategoryIdOrderByDisplayOrderAsc(UUID categoryId);

    List<Product> findByBrandIdOrderByDisplayOrderAsc(UUID brandId);

    long countByActiveTrue();

    long countByCategoryIdAndActiveTrueAndPublishedTrue(UUID categoryId);

    long countByBrandIdAndActiveTrueAndPublishedTrue(UUID brandId);

    // Bounded to one brand's live catalog - used to derive that brand's
    // category breakdown and (via the categories found) related brands,
    // without a bespoke aggregate query.
    List<Product> findByBrandIdAndActiveTrueAndPublishedTrue(UUID brandId);

    // Bounded to one category's live catalog - used to derive that
    // category's brand/price-range filter metadata without a bespoke
    // aggregate query (see StoreCategoryDetailServiceImpl).
    List<Product> findByCategoryIdAndActiveTrueAndPublishedTrue(UUID categoryId);

    List<Product> findByCategoryIdInAndActiveTrueAndPublishedTrueAndBrandIdNot(List<UUID> categoryIds, UUID excludedBrandId);

    Page<Product> findByFeaturedTrueOrderByDisplayOrderAsc(Pageable pageable);

    Page<Product> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
