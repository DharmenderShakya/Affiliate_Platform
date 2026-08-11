package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductSearchRequest;
import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.dto.response.CategoryFiltersResponse;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBrandSummary;
import com.affiliate.service.dto.response.StoreCategorySummary;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Product;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.BrandService;
import com.affiliate.service.service.CategoryService;
import com.affiliate.service.service.ProductService;
import com.affiliate.service.service.StoreCategoryDetailService;
import com.affiliate.service.util.ProductSortResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Composes the /store/category/{slug} page: category summary, filterable
 * product listing, and filter-sidebar metadata scoped to that category's
 * live catalog. Mirrors StoreBrandDetailServiceImpl's resolve-then-query
 * pattern, applied to categories.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreCategoryDetailServiceImpl implements StoreCategoryDetailService {

    private static final int DEFAULT_PAGE_SIZE = 20;

    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;
    private final BrandService brandService;
    private final ProductService productService;
    private final ProductRepository productRepository;

    @Override
    public StoreCategorySummary getDetail(String slug) {
        CategoryResponse category = resolveActiveCategory(slug);
        long productCount = productRepository.countByCategoryIdAndActiveTrueAndPublishedTrue(category.id());
        return new StoreCategorySummary(
                category.id(), category.name(), category.slug(), category.imageUrl(), category.parentId(), productCount);
    }

    @Override
    public Page<ProductResponse> getProducts(
            String slug, String keyword, String brand, BigDecimal minPrice, BigDecimal maxPrice, BigDecimal rating,
            String availability, Boolean discount, Boolean featured, Boolean trending, Boolean bestSeller,
            String sort, Integer page, Integer size) {
        CategoryResponse category = resolveActiveCategory(slug);
        UUID brandId = resolveBrandId(brand);
        Boolean active = resolveAvailability(availability);

        ProductSearchRequest criteria = new ProductSearchRequest(
                keyword, category.id(), brandId, active, featured, true, minPrice, maxPrice, rating, discount, bestSeller, trending);

        int resolvedPage = page != null && page >= 0 ? page : 0;
        int resolvedSize = size != null && size > 0 ? Math.min(size, 100) : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(resolvedPage, resolvedSize, ProductSortResolver.resolve(sort));

        return productService.search(criteria, pageable);
    }

    @Override
    public CategoryFiltersResponse getFilters(String slug) {
        CategoryResponse category = resolveActiveCategory(slug);
        List<Product> products = productRepository.findByCategoryIdAndActiveTrueAndPublishedTrue(category.id());

        List<StoreBrandSummary> brands = buildBrandSummaries(products);
        BigDecimal minPrice = products.stream().map(Product::getPrice).min(Comparator.naturalOrder()).orElse(null);
        BigDecimal maxPrice = products.stream().map(Product::getPrice).max(Comparator.naturalOrder()).orElse(null);

        List<StoreCategorySummary> subCategories = categoryRepository.findByParentIdOrderByDisplayOrderAsc(category.id()).stream()
                .filter(Category::isActive)
                .map(child -> new StoreCategorySummary(
                        child.getId(), child.getName(), child.getSlug(), child.getImageUrl(), category.id(),
                        productRepository.countByCategoryIdAndActiveTrueAndPublishedTrue(child.getId())))
                .toList();

        return new CategoryFiltersResponse(brands, minPrice, maxPrice, subCategories);
    }

    private List<StoreBrandSummary> buildBrandSummaries(List<Product> products) {
        Map<UUID, Brand> brandsById = products.stream()
                .map(Product::getBrand)
                .filter(brandEntity -> brandEntity != null && brandEntity.isActive())
                .collect(Collectors.toMap(Brand::getId, Function.identity(), (a, b) -> a));

        Map<UUID, Long> countByBrand = products.stream()
                .filter(p -> p.getBrand() != null && p.getBrand().isActive())
                .collect(Collectors.groupingBy(p -> p.getBrand().getId(), Collectors.counting()));

        return countByBrand.entrySet().stream()
                .sorted(Map.Entry.<UUID, Long>comparingByValue().reversed())
                .map(entry -> {
                    Brand brandEntity = brandsById.get(entry.getKey());
                    return new StoreBrandSummary(
                            brandEntity.getId(), brandEntity.getName(), brandEntity.getSlug(), brandEntity.getLogoUrl(), entry.getValue());
                })
                .toList();
    }

    // Defaults to "in stock" (active=true) when no explicit availability is
    // requested - same intentional rule as StoreProductController.
    private Boolean resolveAvailability(String availability) {
        if (availability == null || availability.isBlank()) {
            return true;
        }
        return switch (availability.trim().toLowerCase()) {
            case "out_of_stock" -> false;
            default -> true;
        };
    }

    private UUID resolveBrandId(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        BrandResponse brandResponse = brandService.getBySlug(slug);
        if (!brandResponse.active()) {
            throw new BrandNotFoundException(slug);
        }
        return brandResponse.id();
    }

    private CategoryResponse resolveActiveCategory(String slug) {
        CategoryResponse category = categoryService.getBySlug(slug);
        if (!category.active()) {
            throw new CategoryNotFoundException(slug);
        }
        return category;
    }
}
